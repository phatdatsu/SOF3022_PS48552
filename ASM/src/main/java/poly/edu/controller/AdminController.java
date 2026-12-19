package poly.edu.controller;
import java.math.BigDecimal;
import java.nio.file.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import poly.edu.entity.*;
import poly.edu.repository.*;

@Controller @RequestMapping("/admin")
public class AdminController {
    private final ConsultationCategoryRepository categories;private final ConsultationPackageRepository packages;private final ConsultantRepository consultants;private final AccountRepository accounts;private final BookingRepository bookings;private final BookingDetailRepository details;private final BCryptPasswordEncoder encoder;
    public AdminController(ConsultationCategoryRepository c,ConsultationPackageRepository p,ConsultantRepository s,AccountRepository a,BookingRepository b,BookingDetailRepository d,BCryptPasswordEncoder e){categories=c;packages=p;consultants=s;accounts=a;bookings=b;details=d;encoder=e;}
    @GetMapping({"","/dashboard","/report/index"}) public String dashboard(Model m){
        m.addAttribute("categoryReport",bookings.categoryReport());m.addAttribute("customerReport",bookings.customerReport(PageRequest.of(0,10)));m.addAttribute("consultantReport",bookings.consultantReport());return "admin/dashboard";
    }
    @GetMapping("/category/index") public String category(@RequestParam(required=false) String edit,Model m){m.addAttribute("items",categories.findAll());m.addAttribute("item",edit==null?new ConsultationCategory():categories.findById(edit).orElseThrow());return "admin/category";}
    @PostMapping("/category/save") public String categorySave(@RequestParam String id,@RequestParam String name,RedirectAttributes f){
        if(!id.matches("[A-Za-z0-9_-]{1,20}")||name.isBlank()||name.length()>100)f.addFlashAttribute("error","Dữ liệu không hợp lệ.");
        else{ConsultationCategory c=categories.findById(id).orElseGet(ConsultationCategory::new);c.setId(id);c.setName(name.trim());categories.save(c);}return "redirect:/admin/category/index";
    }
    @PostMapping("/category/delete/{id}") public String categoryDelete(@PathVariable String id,RedirectAttributes f){
        if(!packages.findByCategory_Id(id).isEmpty())f.addFlashAttribute("error","Loại đang có gói tư vấn.");else categories.deleteById(id);return "redirect:/admin/category/index";
    }
    @GetMapping({"/package/index","/package/page"}) public String pkg(@RequestParam(required=false) Integer edit,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="name") String sort,Model m){
        if(!Set.of("id","name","price").contains(sort))sort="name";m.addAttribute("page",packages.findAll(PageRequest.of(Math.max(page,0),6,Sort.by(sort).and(Sort.by("id")))));m.addAttribute("sort",sort);m.addAttribute("categories",categories.findAll());m.addAttribute("item",edit==null?new ConsultationPackage():packages.findById(edit).orElseThrow());return "admin/package";
    }
    @PostMapping("/package/save") public String pkgSave(@RequestParam(required=false) Integer id,@RequestParam String name,@RequestParam String categoryId,@RequestParam BigDecimal price,@RequestParam Integer duration,@RequestParam String description,@RequestParam(defaultValue="false") boolean active,@RequestParam(required=false) MultipartFile imageFile,RedirectAttributes f){
        if(name.isBlank()||name.length()>150||price.signum()<0||price.precision()>18||price.scale()>2||duration<1||duration>120||description.length()>500||!categories.existsById(categoryId)){f.addFlashAttribute("error","Dữ liệu không hợp lệ.");return "redirect:/admin/package/index";}
        ConsultationPackage p=id==null?new ConsultationPackage():packages.findById(id).orElseThrow();p.setName(name.trim());p.setCategory(categories.findById(categoryId).orElseThrow());p.setPrice(price);p.setDuration(duration);p.setDescription(description);p.setActive(active);
        if(imageFile!=null&&!imageFile.isEmpty()){
            try{
                // Decode and re-encode images, never serve arbitrary uploaded HTML/SVG.
                java.awt.image.BufferedImage img=javax.imageio.ImageIO.read(imageFile.getInputStream());
                if(img==null||img.getWidth()>4000||img.getHeight()>4000)throw new IllegalArgumentException();
                Path dir=poly.edu.config.WebMvcConfig.UPLOAD_DIR;Files.createDirectories(dir);String file=UUID.randomUUID()+".png";javax.imageio.ImageIO.write(img,"png",dir.resolve(file).toFile());p.setImage("upload:"+file);
            }catch(Exception e){f.addFlashAttribute("error","Ảnh không hợp lệ.");return "redirect:/admin/package/index";}
        }
        packages.save(p);return "redirect:/admin/package/index";
    }
    @PostMapping("/package/delete/{id}") public String pkgDelete(@PathVariable Integer id,RedirectAttributes f){try{packages.deleteById(id);}catch(DataIntegrityViolationException ex){f.addFlashAttribute("error","Gói đã có lịch đặt, không thể xóa.");}return "redirect:/admin/package/index";}
    @GetMapping("/consultant/index") public String consultant(@RequestParam(required=false) Integer edit,@RequestParam(defaultValue="") String keyword,Model m){m.addAttribute("items",consultants.findBySpecialtyContainingIgnoreCase(keyword));m.addAttribute("item",edit==null?new Consultant():consultants.findById(edit).orElseThrow());return "admin/consultant";}
    @PostMapping("/consultant/save") public String consultantSave(@RequestParam(required=false) Integer id,@RequestParam String fullName,@RequestParam String email,@RequestParam String specialty,@RequestParam(defaultValue="false") boolean active,RedirectAttributes f){
        if(fullName.isBlank()||fullName.length()>100||specialty.isBlank()||specialty.length()>100||email.length()>100||!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")){f.addFlashAttribute("error","Dữ liệu không hợp lệ.");return "redirect:/admin/consultant/index";}
        Consultant c=id==null?new Consultant():consultants.findById(id).orElseThrow();c.setFullName(fullName.trim());c.setEmail(email.trim());c.setSpecialty(specialty.trim());c.setActive(active);try{consultants.save(c);}catch(DataIntegrityViolationException e){f.addFlashAttribute("error","Email trùng.");}return "redirect:/admin/consultant/index";
    }
    @PostMapping("/consultant/delete/{id}") public String consultantDelete(@PathVariable Integer id,RedirectAttributes f){try{consultants.deleteById(id);}catch(DataIntegrityViolationException e){f.addFlashAttribute("error","Chuyên viên đang liên kết tài khoản/lịch.");}return "redirect:/admin/consultant/index";}
    @GetMapping("/account/index") public String account(@RequestParam(required=false) String edit,@RequestParam(defaultValue="") String keyword,@RequestParam(defaultValue="") String role,Model m){
        m.addAttribute("items",accounts.findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(keyword,keyword).stream().filter(a->role.isBlank()||role.equals(a.getRole())).toList());m.addAttribute("item",edit==null?new Account():accounts.findById(edit).orElseThrow());m.addAttribute("consultants",consultants.findAll());return "admin/account";
    }
    @PostMapping("/account/save") public String accountSave(@RequestAttribute("currentAccount") Account current,@RequestParam String username,@RequestParam String fullname,@RequestParam String email,@RequestParam String role,@RequestParam(defaultValue="false") boolean active,@RequestParam(defaultValue="") String password,@RequestParam(required=false) Integer consultantId,RedirectAttributes f){
        boolean existing=accounts.existsById(username);
        if(!username.matches("[A-Za-z0-9_.-]{3,50}")||fullname.isBlank()||fullname.length()>100||email.length()>100||!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")||!Set.of("ADMIN","CONSULTANT","STUDENT").contains(role)||("CONSULTANT".equals(role)&&(consultantId==null||!consultants.existsById(consultantId)))||((!existing||!password.isBlank())&&(password.length()<8||password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72))||(username.equals(current.getUsername())&&(!active||!role.equals("ADMIN")))){
            f.addFlashAttribute("error","Dữ liệu không hợp lệ hoặc không được tự khóa tài khoản.");return "redirect:/admin/account/index";
        }
        Account a=accounts.findById(username).orElseGet(Account::new);a.setUsername(username);a.setFullname(fullname);a.setEmail(email);a.setRole(role);a.setActive(active);a.setConsultant("CONSULTANT".equals(role)?consultants.findById(consultantId).orElseThrow():null);if(!password.isBlank())a.setPassword(encoder.encode(password));try{accounts.save(a);}catch(DataIntegrityViolationException e){f.addFlashAttribute("error","Email đã tồn tại.");}return "redirect:/admin/account/index";
    }
    @PostMapping("/account/delete/{id}") public String accountDelete(@RequestAttribute("currentAccount") Account a,@PathVariable String id,RedirectAttributes f){if(id.equals(a.getUsername()))f.addFlashAttribute("error","Không thể xóa tài khoản đang đăng nhập.");else try{accounts.deleteById(id);}catch(DataIntegrityViolationException e){f.addFlashAttribute("error","Tài khoản đã có lịch đặt.");}return "redirect:/admin/account/index";}
    @PostMapping("/booking/status") public String bookingStatus(@RequestParam Long id,@RequestParam String status,RedirectAttributes f){Booking b=bookings.findById(id).orElseThrow();String old=b.getStatus();if((old.equals("NEW")&&Set.of("CONFIRMED","CANCELLED").contains(status))||(old.equals("CONFIRMED")&&Set.of("DONE","CANCELLED").contains(status))){b.setStatus(status);bookings.save(b);}else f.addFlashAttribute("error","Chuyển trạng thái không hợp lệ.");return "redirect:/booking/detail/"+id;}
    @PostMapping("/booking/paid") public String paid(@RequestParam Long id,@RequestParam boolean paid){BookingDetail d=details.findById(id).orElseThrow();if(!"CANCELLED".equals(d.getBooking().getStatus())){d.setPaid(paid);details.save(d);}return "redirect:/booking/detail/"+d.getBooking().getId();}
}
