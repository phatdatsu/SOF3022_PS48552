package poly.edu.service;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import poly.edu.entity.*;
import poly.edu.repository.*;
import java.time.*;
import java.util.*;
import java.math.BigDecimal;

@Service
public class BookingService {
    public record CartItem(Integer packageId,Integer consultantId,LocalDate date,String time){}
    public static final List<String> SLOTS=List.of("08:00 - 10:00","10:00 - 12:00","14:00 - 16:00","16:00 - 18:00");
    private final BookingRepository bookings;private final BookingDetailRepository details;private final ConsultationPackageRepository packages;private final ConsultantRepository consultants;private final AccountRepository accounts;
    public BookingService(BookingRepository b,BookingDetailRepository d,ConsultationPackageRepository p,ConsultantRepository c,AccountRepository a){bookings=b;details=d;packages=p;consultants=c;accounts=a;}
    @Transactional
    public Booking checkout(String username,Collection<CartItem> cart,String note){
        return checkout(username,cart,note,null,null);
    }
    @Transactional
    public Booking checkout(String username,Collection<CartItem> cart,String note,BookingForm form,byte[] attachment){
        if(cart.isEmpty())throw new IllegalArgumentException("Giỏ đặt lịch đang trống.");
        if(note!=null&&note.length()>255)throw new IllegalArgumentException("Ghi chú tối đa 255 ký tự.");
        Account a=accounts.findById(username).orElseThrow();
        if(!Boolean.TRUE.equals(a.getActive())||!"STUDENT".equals(a.getRole()))throw new IllegalArgumentException("Chỉ sinh viên được đặt lịch.");
        // Lock consultant rows in consistent order to serialize conflicting checkouts.
        Map<Integer,Consultant> locked=new HashMap<>();
        for(Integer id:cart.stream().map(CartItem::consultantId).distinct().sorted().toList())
            locked.put(id,consultants.lockById(id).orElseThrow(()->new IllegalArgumentException("Chuyên viên không tồn tại.")));
        Booking b=new Booking();b.setAccount(a);b.setBookingDate(LocalDate.now());b.setStatus("NEW");b.setNote(note);
        b.setContactName(form==null?a.getFullname():form.getFullName());
        b.setContactEmail(form==null?a.getEmail():form.getEmail());
        if(form!=null){b.setPhone(form.getPhone());b.setAttachment(attachment);}
        Set<String> reserved=new HashSet<>();
        for(CartItem item:cart){
            ConsultationPackage p=packages.findById(item.packageId()).orElseThrow(()->new IllegalArgumentException("Gói không tồn tại."));
            Consultant c=locked.get(item.consultantId());
            if(!Boolean.TRUE.equals(p.getActive())||!Boolean.TRUE.equals(c.getActive()))throw new IllegalArgumentException("Gói hoặc chuyên viên đã ngừng hoạt động.");
            if(item.date()==null||item.date().isBefore(LocalDate.now())||!SLOTS.contains(item.time())||p.getDuration()>120)throw new IllegalArgumentException("Ngày/giờ không hợp lệ hoặc gói vượt thời lượng khung giờ.");
            String key=c.getId()+"|"+item.date()+"|"+item.time();
            if(!reserved.add(key)||details.existsByConsultant_IdAndPreferredDateAndPreferredTimeAndBooking_StatusNot(c.getId(),item.date(),item.time(),"CANCELLED"))
                throw new IllegalArgumentException("Khung giờ chuyên viên đã được đặt.");
            BookingDetail d=new BookingDetail();d.setBooking(b);d.setConsultationPackage(p);d.setConsultant(c);d.setPrice(p.getPrice());d.setPreferredDate(item.date());d.setPreferredTime(item.time());d.setPaid(false);b.getDetails().add(d);
        }
        return bookings.save(b);
    }
    public List<Booking> visible(Account a){
        return switch(a.getRole()){
            case "ADMIN" -> bookings.findAll(org.springframework.data.domain.Sort.by("id").descending());
            case "CONSULTANT" -> a.getConsultant()==null?List.of():bookings.forConsultant(a.getConsultant().getId());
            default -> bookings.findByAccount_UsernameOrderByIdDesc(a.getUsername());
        };
    }
    public Booking owned(Long id, Account a){
        Booking b=bookings.findById(id).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
        boolean ok="ADMIN".equals(a.getRole())||("STUDENT".equals(a.getRole())&&b.getAccount().getUsername().equals(a.getUsername()))||("CONSULTANT".equals(a.getRole())&&a.getConsultant()!=null&&b.getDetails().stream().anyMatch(d->d.getConsultant().getId().equals(a.getConsultant().getId())));
        if(!ok)throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN);
        return b;
    }
    @Transactional public void cancel(Long id,Account a){
        Booking b=owned(id,a);
        if(!"STUDENT".equals(a.getRole())||!"NEW".equals(b.getStatus()))throw new IllegalArgumentException("Chỉ sinh viên được hủy lịch NEW.");
        b.setStatus("CANCELLED");bookings.save(b);
    }
}
