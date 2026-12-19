package poly.edu.lab7.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import poly.edu.lab6.entity.Workshop;
import poly.edu.lab7.service.WorkshopService;

@Controller("lab7WorkshopController")
@RequestMapping("/lab7")
public class WorkshopController {

    private final WorkshopService service;

    public WorkshopController(WorkshopService service) {
        this.service = service;
    }

    @GetMapping({ "", "/" })
    public String home() {
        return "lab7/index";
    }

    // Bài 1
    @GetMapping("/workshop")
    public String index(
            @RequestParam(defaultValue = "all") String type,
            @RequestParam(required = false) String topic,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) BigDecimal minFee,
            @RequestParam(required = false) BigDecimal maxFee,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Model model) {

        List<Workshop> items = service.findAll();

        switch (type) {

            case "topic":
                if (topic != null && !topic.isBlank()) {
                    items = service.findByTopic(topic);
                }
                break;

            case "active":
                if (active != null) {
                    items = service.findByActive(active);
                }
                break;

            case "fee":
                if (minFee != null && maxFee != null) {
                    if (minFee.compareTo(maxFee) <= 0) {
                        items = service.findByFeeBetween(
                                minFee, maxFee);
                    } else {
                        items = List.of();
                        model.addAttribute("error",
                                "Học phí tối thiểu không hợp lệ");
                    }
                }
                break;

            case "title":
                if (keyword != null) {
                    items = service.findByTitle(keyword);
                }
                break;

            case "date":
                if (date != null) {
                    items = service.findByEventDateAfter(date);
                }
                break;

            case "named":
                items = service.findActiveWorkshops();
                break;
        }

        model.addAttribute("items", items);
        model.addAttribute("topics", service.findAllTopics());

        return "lab7/workshop/index";
    }

    // Bài 2
    @GetMapping("/workshop/search")
    public String search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String topic,
            @RequestParam(required = false) BigDecimal minFee,
            @RequestParam(required = false) BigDecimal maxFee,
            @RequestParam(required = false) Boolean active,
            Model model) {

        List<Workshop> items;

        if (minFee != null && maxFee != null
                && minFee.compareTo(maxFee) > 0) {

            items = List.of();

            model.addAttribute("error",
                    "Học phí tối thiểu không được lớn hơn tối đa");

        } else {

            items = service.search(
                    keyword, topic, minFee, maxFee, active);
        }

        model.addAttribute("items", items);
        model.addAttribute("topics", service.findAllTopics());
        model.addAttribute("keyword", keyword);
        model.addAttribute("topic", topic);
        model.addAttribute("minFee", minFee);
        model.addAttribute("maxFee", maxFee);
        model.addAttribute("active", active);

        return "lab7/workshop/search";
    }

    // Bài 4
    @GetMapping("/workshop/page")
    public String page(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int p,
            @RequestParam(defaultValue = "eventDate") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            Model model) {

        Page<Workshop> page = service.searchPage(
                keyword, p, sortBy, direction);

        if (page.getTotalPages() > 0
                && page.getNumber() >= page.getTotalPages()) {

            page = service.searchPage(
                    keyword,
                    page.getTotalPages() - 1,
                    sortBy,
                    direction);
        }

        model.addAttribute("items", page.getContent());
        model.addAttribute("page", page);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("direction", direction);

        return "lab7/workshop/page";
    }
}