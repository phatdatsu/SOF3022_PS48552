package poly.edu.lab7.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import poly.edu.lab7.projection.WorkshopReport;
import poly.edu.lab7.service.ReportService;

@Controller("lab7ReportController")
@RequestMapping("/lab7/report")
public class ReportController {

    private final ReportService service;

    public ReportController(ReportService service) {
        this.service = service;
    }

    // Bài 5
    @GetMapping("/workshop")
    public String workshopReport(Model model) {

        List<WorkshopReport> items = service.getWorkshopReport();

        model.addAttribute("items", items);

        model.addAttribute("totalRevenue",
                service.getTotalRevenue());

        return "lab7/report/workshop-report";
    }

    @GetMapping("/paid")
    public String paidReport(Model model) {

        List<WorkshopReport> items = service.getWorkshopReport();

        long totalPaid = items.stream()
                .mapToLong(WorkshopReport::getTotalPaid)
                .sum();

        long totalUnpaid = items.stream()
                .mapToLong(WorkshopReport::getTotalUnpaid)
                .sum();

        model.addAttribute("items", items);
        model.addAttribute("totalPaid", totalPaid);
        model.addAttribute("totalUnpaid", totalUnpaid);

        model.addAttribute("totalRevenue",
                service.getTotalRevenue());

        return "lab7/report/paid-report";
    }

    // Bài 6
    @GetMapping("/top")
    public String topWorkshop(Model model) {

        model.addAttribute("items",
                service.getTopWorkshopNative());

        return "lab7/report/top-workshop";
    }
}