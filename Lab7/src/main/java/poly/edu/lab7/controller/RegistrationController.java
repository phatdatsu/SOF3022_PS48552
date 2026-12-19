package poly.edu.lab7.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import poly.edu.lab6.entity.Registration;
import poly.edu.lab7.service.RegistrationService;
import poly.edu.lab7.service.WorkshopService;

@Controller("lab7RegistrationController")
@RequestMapping("/lab7/registration")
public class RegistrationController {

    private final RegistrationService service;
    private final WorkshopService workshopService;

    public RegistrationController(
            RegistrationService service,
            WorkshopService workshopService) {

        this.service = service;
        this.workshopService = workshopService;
    }

    @GetMapping
    public String index(
            @RequestParam(defaultValue = "all") String type,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) Boolean paid,
            @RequestParam(required = false) Long workshopId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Model model) {

        List<Registration> items = service.findAll();

        switch (type) {

            case "email":
                if (email != null) {
                    items = service.findByEmail(email);
                }
                break;

            case "paid":
                if (paid != null) {
                    items = service.findByPaid(paid);
                }
                break;

            case "workshop":
                if (workshopId != null) {
                    items = service.findByWorkshop(workshopId);
                }
                break;

            case "date":
                if (date != null) {
                    items = service.findByDate(date);
                }
                break;

            case "name":
                if (keyword != null) {
                    items = service.findByStudentName(keyword);
                }
                break;

            case "search":
                items = service.search(
                        email, paid, workshopId, date, keyword);
                break;
        }

        model.addAttribute("items", items);
        model.addAttribute("workshops", workshopService.findAll());

        model.addAttribute("email", email);
        model.addAttribute("paid", paid);
        model.addAttribute("workshopId", workshopId);
        model.addAttribute("keyword", keyword);
        model.addAttribute("date", date);

        return "lab7/registration/index";
    }
}