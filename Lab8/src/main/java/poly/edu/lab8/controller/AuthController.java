package poly.edu.lab8.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import poly.edu.lab8.entity.Account;
import poly.edu.lab8.repository.AccountRepository;

@Controller("lab8AuthController")
@RequestMapping("/lab8/auth")
public class AuthController {

    private final AccountRepository repository;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthController(AccountRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/login")
    public String login() {

        return "lab8/auth/login";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam String username,
            @RequestParam String password,
            HttpServletRequest request,
            Model model) {

        Account account = repository
                .findByUsername(username.trim())
                .orElse(null);

        if (account == null
                || !encoder.matches(
                        password, account.getPassword())) {

            model.addAttribute(
                    "error",
                    "Sai tài khoản hoặc mật khẩu");

            return "lab8/auth/login";
        }

        HttpSession session = request.getSession();

        request.changeSessionId();

        session.setAttribute(
                "lab8Username",
                account.getUsername());

        session.setAttribute(
                "lab8Fullname",
                account.getFullname());

        session.setAttribute(
                "lab8Role",
                account.getRole());

        return "redirect:/lab8";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {

        session.removeAttribute("lab8Username");
        session.removeAttribute("lab8Fullname");
        session.removeAttribute("lab8Role");

        return "redirect:/lab8/auth/login";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {

        return "lab8/auth/access-denied";
    }

    // Tao 3 tai khoan mau khi chay project
    @Bean("lab8AccountInitializer")
    public ApplicationRunner initAccounts() {

        return args -> {

            createAccount(
                    "admin", "123456",
                    "Administrator", "ADMIN");

            createAccount(
                    "staff", "123456",
                    "Nhan vien", "STAFF");

            createAccount(
                    "user", "123456",
                    "Sinh vien", "USER");
        };
    }

    private void createAccount(
            String username,
            String password,
            String fullname,
            String role) {

        if (repository.findByUsername(username).isPresent()) {
            return;
        }

        Account account = new Account();

        account.setUsername(username);
        account.setPassword(encoder.encode(password));
        account.setFullname(fullname);
        account.setRole(role);

        repository.save(account);
    }
}
