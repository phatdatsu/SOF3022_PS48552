package poly.edu.lab8.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import poly.edu.lab8.repository.AccountRepository;
import poly.edu.lab8.repository.WorkshopRepository;
import poly.edu.lab8.repository.RegistrationRepository;

@Controller("lab8AdminController")
@RequestMapping("/lab8/admin")
public class AdminController {

    private final AccountRepository accountRepository;

    private final WorkshopRepository workshopRepository;

    private final RegistrationRepository registrationRepository;

    public AdminController(
            AccountRepository accountRepository,
            WorkshopRepository workshopRepository,
            RegistrationRepository registrationRepository) {

        this.accountRepository = accountRepository;
        this.workshopRepository = workshopRepository;
        this.registrationRepository = registrationRepository;
    }

    @GetMapping({ "", "/index" })
    public String index(Model model) {

        model.addAttribute(
                "totalAccounts",
                accountRepository.count());

        model.addAttribute(
                "totalWorkshops",
                workshopRepository.count());

        model.addAttribute(
                "totalRegistrations",
                registrationRepository.count());

        model.addAttribute(
                "accounts",
                accountRepository.findAll());

        return "lab8/admin/index";
    }
}