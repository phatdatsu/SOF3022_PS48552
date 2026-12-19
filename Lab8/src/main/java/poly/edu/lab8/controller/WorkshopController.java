package poly.edu.lab8.controller;

import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import poly.edu.lab8.entity.Workshop;
import poly.edu.lab8.entity.Registration;
import poly.edu.lab8.repository.WorkshopRepository;
import poly.edu.lab8.repository.RegistrationRepository;
import poly.edu.lab8.service.MailService;

@Controller("lab8WorkshopController")
@RequestMapping("/lab8")
public class WorkshopController {

    private final WorkshopRepository workshopRepository;

    private final RegistrationRepository registrationRepository;

    private final MailService mailService;

    public WorkshopController(
            WorkshopRepository workshopRepository,
            RegistrationRepository registrationRepository,
            MailService mailService) {

        this.workshopRepository = workshopRepository;
        this.registrationRepository = registrationRepository;
        this.mailService = mailService;
    }

    @GetMapping({ "", "/" })
    public String home() {

        return "lab8/index";
    }

    @GetMapping("/workshop/index")
    public String index(Model model) {

        model.addAttribute(
                "workshops",
                workshopRepository.findAll());

        return "lab8/workshop/index";
    }

    @PostMapping("/workshop/register")
    public String register(
            @RequestParam Long workshopId,
            @RequestParam String studentName,
            @RequestParam String email,
            @RequestParam String phone,
            RedirectAttributes redirect) {

        Workshop workshop = workshopRepository
                .findById(workshopId)
                .orElse(null);

        if (workshop == null) {

            redirect.addFlashAttribute(
                    "error",
                    "Workshop không tồn tại");

            return "redirect:/lab8/workshop/index";
        }

        if (studentName.isBlank()
                || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            redirect.addFlashAttribute(
                    "error",
                    "Tên hoặc email không hợp lệ");

            return "redirect:/lab8/workshop/index";
        }

        if (workshop.getEventDate() == null
                || workshop.getEventDate()
                        .isBefore(LocalDate.now())) {

            redirect.addFlashAttribute(
                    "error",
                    "Workshop đã hết hạn đăng ký");

            return "redirect:/lab8/workshop/index";
        }

        long total = registrationRepository
                .countByWorkshop_Id(workshopId);

        if (workshop.getCapacity() != null
                && total >= workshop.getCapacity()) {

            redirect.addFlashAttribute(
                    "error",
                    "Workshop đã hết chỗ");

            return "redirect:/lab8/workshop/index";
        }

        Registration registration = new Registration();

        registration.setStudentName(studentName.trim());
        registration.setEmail(email.trim());
        registration.setPhone(phone.trim());
        registration.setWorkshop(workshop);
        registration.setRegisteredDate(LocalDate.now());
        registration.setPaid(false);

        registrationRepository.save(registration);

        // Dang ky thanh cong thi dua email vao queue
        try {

            mailService.queueRegistration(registration);

            redirect.addFlashAttribute(
                    "message",
                    "Đăng ký thành công! Email đang chờ gửi.");

        } catch (Exception e) {

            redirect.addFlashAttribute(
                    "message",
                    "Đăng ký thành công nhưng chưa thể gửi email.");
        }

        return "redirect:/lab8/workshop/index";
    }

    @GetMapping({
            "/workshop/manage",
            "/workshop/manage/index"
    })
    public String manage(Model model) {

        model.addAttribute(
                "registrations",
                registrationRepository.findAll());

        return "lab8/workshop/manage";
    }
}