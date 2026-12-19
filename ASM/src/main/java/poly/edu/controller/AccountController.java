package poly.edu.controller;
import jakarta.servlet.http.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import poly.edu.entity.Account;
import poly.edu.repository.AccountRepository;

@Controller
public class AccountController {
    private final AccountRepository accounts;private final BCryptPasswordEncoder encoder;private final JavaMailSender mail;
    @Value("${spring.mail.username:}") private String from;
    private record Reset(String username,Instant expires){}
    private final Map<String,Reset> resets=new ConcurrentHashMap<>();
    public AccountController(AccountRepository r,BCryptPasswordEncoder e,JavaMailSender m){accounts=r;encoder=e;mail=m;}
    private boolean validPassword(String pass){return pass!=null&&pass.length()>=8&&pass.getBytes(java.nio.charset.StandardCharsets.UTF_8).length<=72;}
    private boolean validEmail(String email){return email!=null&&email.length()<=100&&email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");}
    @GetMapping("/auth/login") public String login(){return "auth/login";}
    @PostMapping("/auth/login") public String login(@RequestParam String username,@RequestParam String password,HttpServletRequest req,RedirectAttributes flash){
        Account a=accounts.findById(username.trim()).orElse(null);
        if(a==null||!Boolean.TRUE.equals(a.getActive())||!encoder.matches(password,a.getPassword())){flash.addFlashAttribute("error","Sai thông tin đăng nhập hoặc tài khoản bị khóa.");return "redirect:/auth/login";}
        HttpSession s=req.getSession();req.changeSessionId();s.setAttribute("username",a.getUsername());s.setAttribute("role",a.getRole());s.setAttribute("csrf",UUID.randomUUID().toString());return "redirect:"+("STUDENT".equals(a.getRole())&&s.getAttribute("cart")!=null?"/cart/index":"/");
    }
    @PostMapping("/auth/logout") public String logout(HttpSession s){s.invalidate();return "redirect:/";}
    @GetMapping("/auth/access-denied") public String denied(){return "auth/denied";}
    @GetMapping("/account/sign-up") public String signup(){return "account/sign-up";}
    @PostMapping("/account/sign-up") public String signup(@RequestParam String username,@RequestParam String fullname,@RequestParam String email,@RequestParam String password,RedirectAttributes flash){
        username=username.trim();fullname=fullname.trim();email=email.trim();
        if(!username.matches("[A-Za-z0-9_.-]{3,50}")||fullname.isBlank()||fullname.length()>100||!validEmail(email)||!validPassword(password)||accounts.existsById(username)||accounts.findByEmailIgnoreCase(email).isPresent()){
            flash.addFlashAttribute("error","Dữ liệu không hợp lệ hoặc tài khoản/email đã tồn tại.");return "redirect:/account/sign-up";
        }
        Account a=new Account();a.setUsername(username);a.setFullname(fullname);a.setEmail(email);a.setPassword(encoder.encode(password));a.setRole("STUDENT");a.setActive(true);accounts.save(a);flash.addFlashAttribute("message","Đăng ký thành công.");return "redirect:/auth/login";
    }
    @GetMapping("/account/profile") public String profile(@RequestAttribute("currentAccount") Account a,Model m){m.addAttribute("account",a);return "account/profile";}
    @PostMapping("/account/profile") public String profile(@RequestAttribute("currentAccount") Account a,@RequestParam String fullname,@RequestParam String email,RedirectAttributes flash){
        if(fullname.isBlank()||fullname.length()>100||!validEmail(email)||accounts.findByEmailIgnoreCase(email).filter(x->!x.getUsername().equals(a.getUsername())).isPresent())flash.addFlashAttribute("error","Họ tên/email không hợp lệ.");
        else{a.setFullname(fullname.trim());a.setEmail(email.trim());accounts.save(a);flash.addFlashAttribute("message","Đã cập nhật hồ sơ.");}return "redirect:/account/profile";
    }
    @PostMapping("/account/change-password") public String password(@RequestAttribute("currentAccount") Account a,@RequestParam String oldPassword,@RequestParam String password,RedirectAttributes flash){
        if(!validPassword(password)||!encoder.matches(oldPassword,a.getPassword()))flash.addFlashAttribute("error","Mật khẩu hiện tại sai hoặc mật khẩu mới không hợp lệ.");
        else{a.setPassword(encoder.encode(password));accounts.save(a);flash.addFlashAttribute("message","Đã đổi mật khẩu.");}return "redirect:/account/profile";
    }
    @GetMapping("/account/forgot-password") public String forgot(){return "account/forgot";}
    @PostMapping("/account/forgot-password") public String forgot(@RequestParam String email,RedirectAttributes flash){
        resets.entrySet().removeIf(e->e.getValue().expires().isBefore(Instant.now()));
        if(!from.isBlank()) accounts.findByEmailIgnoreCase(email.trim()).filter(a->Boolean.TRUE.equals(a.getActive())).ifPresent(a->{
            String token=UUID.randomUUID().toString();resets.put(token,new Reset(a.getUsername(),Instant.now().plusSeconds(900)));
            SimpleMailMessage m=new SimpleMailMessage();m.setFrom(from);m.setTo(a.getEmail());m.setSubject("CareerPath - Đặt lại mật khẩu");m.setText("Mã xác nhận (15 phút): "+token);
            try{mail.send(m);}catch(Exception e){resets.remove(token);}
        });
        flash.addFlashAttribute("message","Nếu email tồn tại và SMTP hoạt động, mã xác nhận sẽ được gửi.");return "redirect:/account/reset-password";
    }
    @GetMapping("/account/reset-password") public String reset(){return "account/reset";}
    @PostMapping("/account/reset-password") public String reset(@RequestParam String token,@RequestParam String password,RedirectAttributes flash){
        Reset r=resets.get(token);
        if(r==null||r.expires().isBefore(Instant.now())||!validPassword(password)||!resets.remove(token,r)){flash.addFlashAttribute("error","Mã hoặc mật khẩu không hợp lệ.");return "redirect:/account/reset-password";}
        accounts.findById(r.username()).ifPresent(a->{a.setPassword(encoder.encode(password));accounts.save(a);});flash.addFlashAttribute("message","Đã đặt lại mật khẩu.");return "redirect:/auth/login";
    }
}
