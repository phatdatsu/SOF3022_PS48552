package poly.edu.lab8.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import poly.edu.lab8.entity.Registration;
import poly.edu.lab8.repository.RegistrationRepository;
import poly.edu.lab8.service.MailService;

@Controller("lab8MailController")
@RequestMapping("/lab8/mail")
public class MailController {

    private final MailService mailService;

    private final RegistrationRepository repository;

    public MailController(
            MailService mailService,
            RegistrationRepository repository) {

        this.mailService = mailService;
        this.repository = repository;
    }

    @GetMapping({ "", "/index" })
    public String index(Model model, jakarta.servlet.http.HttpSession session) {
        Object role = session.getAttribute("lab8Role");
        boolean allowed = "ADMIN".equals(role) || "STAFF".equals(role);
        model.addAttribute("canSend", allowed);

        model.addAttribute(
                "registrations",
                allowed ? repository.findAll() : java.util.List.of());

        model.addAttribute(
                "queueSize",
                mailService.getQueueSize());

        return "lab8/mail/index";
    }

    // Bai 2 va Bai 3
    @PostMapping("/send")
    public String send(
            @RequestParam Long registrationId,
            @RequestParam String mode,
            RedirectAttributes redirect) {

        Registration registration = repository
                .findById(registrationId)
                .orElse(null);

        if (registration == null) {

            redirect.addFlashAttribute(
                    "error",
                    "Không tìm thấy đăng ký");

            return "redirect:/lab8/mail/index";
        }

        try {

            if ("queue".equals(mode)) {

                mailService.queueRegistration(registration);

                redirect.addFlashAttribute(
                        "message",
                        "Đã đưa email vào hàng đợi");

            } else {

                mailService.sendRegistration(registration);

                redirect.addFlashAttribute(
                        "message",
                        "Gửi email thành công");
            }

        } catch (Exception e) {

            redirect.addFlashAttribute(
                    "error",
                    "Gửi email thất bại. Kiểm tra cấu hình SMTP.");
        }

        return "redirect:/lab8/mail/index";
    }
}
