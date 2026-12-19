package poly.edu.controller;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import poly.edu.entity.*;
import poly.edu.repository.*;
import poly.edu.service.BookingService;
import poly.edu.service.BookingService.CartItem;

@Controller
public class CartBookingController {
    private final ConsultationPackageRepository packages;private final ConsultantRepository consultants;private final BookingService service;
    public CartBookingController(ConsultationPackageRepository p,ConsultantRepository c,BookingService s){packages=p;consultants=c;service=s;}
    @SuppressWarnings("unchecked") private Map<Integer,CartItem> cart(HttpSession s){
        if(s.getAttribute("cart")==null)s.setAttribute("cart",new LinkedHashMap<Integer,CartItem>());
        return (Map<Integer,CartItem>)s.getAttribute("cart");
    }
    public record CartRow(CartItem item,ConsultationPackage pkg){}
    @GetMapping("/cart/index") public String index(HttpSession s,Model m){
        List<CartRow> rows=new ArrayList<>();
        for(CartItem item:cart(s).values())packages.findById(item.packageId()).ifPresent(p->rows.add(new CartRow(item,p)));
        m.addAttribute("rows",rows);m.addAttribute("consultants",consultants.findByActiveTrue());m.addAttribute("slots",BookingService.SLOTS);m.addAttribute("today",LocalDate.now());m.addAttribute("total",rows.stream().map(r->r.pkg().getPrice()).reduce(BigDecimal.ZERO,BigDecimal::add));return "cart/index";
    }
    @PostMapping("/cart/add/{id}") public String add(@PathVariable Integer id,HttpSession s,RedirectAttributes flash){
        ConsultationPackage p=packages.findById(id).filter(x->Boolean.TRUE.equals(x.getActive())).orElseThrow();
        Consultant c=consultants.findByActiveTrue().stream().findFirst().orElse(null);
        if(c==null){flash.addFlashAttribute("error","Chưa có chuyên viên.");return "redirect:/consultation/list";}
        cart(s).putIfAbsent(p.getId(),new CartItem(id,c.getId(),LocalDate.now().plusDays(1),BookingService.SLOTS.get(0)));return "redirect:/cart/index";
    }
    @PostMapping("/cart/update") public String update(@RequestParam Integer packageId,@RequestParam Integer consultantId,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate date,@RequestParam String time,HttpSession s,RedirectAttributes flash){
        if(cart(s).containsKey(packageId)&&!date.isBefore(LocalDate.now())&&BookingService.SLOTS.contains(time)&&consultants.findById(consultantId).filter(c->Boolean.TRUE.equals(c.getActive())).isPresent())
            cart(s).put(packageId,new CartItem(packageId,consultantId,date,time));
        else flash.addFlashAttribute("error","Thông tin lịch không hợp lệ.");
        return "redirect:/cart/index";
    }
    @PostMapping("/cart/remove/{id}") public String remove(@PathVariable Integer id,HttpSession s){cart(s).remove(id);return "redirect:/cart/index";}
    @PostMapping("/cart/clear") public String clear(HttpSession s){cart(s).clear();return "redirect:/cart/index";}
    @GetMapping("/booking/checkout") public String checkoutPage(){return "redirect:/cart/index";}
    @PostMapping("/booking/checkout") public String checkout(@RequestAttribute("currentAccount") Account a,HttpSession s,@RequestParam(defaultValue="") String note,RedirectAttributes flash){
        if(!a.getRole().equals("STUDENT"))return "redirect:/auth/access-denied";
        try{Booking b=service.checkout(a.getUsername(),List.copyOf(cart(s).values()),note);cart(s).clear();flash.addFlashAttribute("message","Đặt lịch thành công.");return "redirect:/booking/detail/"+b.getId();}
        catch(IllegalArgumentException e){flash.addFlashAttribute("error",e.getMessage());return "redirect:/cart/index";}
    }
    @GetMapping({"/booking/list","/booking/my-packages","/consultant/schedule/index","/admin/booking/index"})
    public String list(@RequestAttribute("currentAccount") Account a,Model m,@RequestParam(required=false) String status,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate date,@RequestParam(required=false) Integer consultantId){
        m.addAttribute("bookings",service.visible(a).stream().filter(b->status==null||status.isBlank()||b.getStatus().equals(status)).filter(b->date==null||b.getBookingDate().equals(date)).filter(b->consultantId==null||b.getDetails().stream().anyMatch(d->d.getConsultant().getId().equals(consultantId))).toList());
        m.addAttribute("consultants",consultants.findAll());return "booking/list";
    }
    @GetMapping("/booking/detail/{id}") public String detail(@PathVariable Long id,@RequestAttribute("currentAccount") Account a,Model m){
        Booking b=service.owned(id,a);m.addAttribute("booking",b);m.addAttribute("details",b.getDetails().stream().filter(d->!"CONSULTANT".equals(a.getRole())||d.getConsultant().getId().equals(a.getConsultant().getId())).toList());return "booking/detail";
    }
    @PostMapping("/booking/cancel/{id}") public String cancel(@PathVariable Long id,@RequestAttribute("currentAccount") Account a,RedirectAttributes flash){
        try{service.cancel(id,a);flash.addFlashAttribute("message","Đã hủy lịch.");}catch(IllegalArgumentException e){flash.addFlashAttribute("error",e.getMessage());}
        return "redirect:/booking/list";
    }
}
