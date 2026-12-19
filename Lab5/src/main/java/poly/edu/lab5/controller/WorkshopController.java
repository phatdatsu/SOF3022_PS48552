package poly.edu.lab5.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import poly.edu.lab5.service.NotificationService;
import poly.edu.lab5.service.WorkshopService;

@Controller("lab5WorkshopController")
@RequestMapping("/lab5")
public class WorkshopController {

    @Autowired
    private WorkshopService workshopService;

    @Autowired
    @Qualifier("emailNoti")
    private NotificationService emailNotificationService;

    @Autowired
    @Qualifier("smsNoti")
    private NotificationService smsNotificationService;

    @Autowired
    @Qualifier("webNoti")
    private NotificationService webNotificationService;

    @Autowired
    @Qualifier("currentSemester")
    private String currentSemester;

    @Autowired
    @Qualifier("organizerName")
    private String organizerName;

    @GetMapping({ "", "/workshop" })
    public String index(Model model) {
        loadCommonData(model);
        return "lab5/workshop";
    }

    @PostMapping("/workshop/register")
    public String register(
            @RequestParam String studentId,
            @RequestParam String studentName,
            @RequestParam String email,
            @RequestParam String workshopId,
            Model model) {

        String result = workshopService.registerWorkshop(
                studentId,
                studentName,
                email,
                workshopId);

        if (result.startsWith("SUCCESS")) {

            model.addAttribute(
                    "successMsg",
                    result.replace("SUCCESS: ", ""));

            String wsTitle = workshopService.getWorkshopTitle(workshopId);

            String notiLog = emailNotificationService.sendNotification(
                    email, wsTitle);

            model.addAttribute("notiOutput", notiLog);

        } else {

            model.addAttribute(
                    "errorMsg",
                    result.replace("ERROR: ", ""));
        }

        loadCommonData(model);

        return "lab5/workshop";
    }

    @PostMapping("/workshop/notify-preview")
    public String previewNotification(
            @RequestParam String channel,
            @RequestParam(defaultValue = "student@example.invalid") String target,
            @RequestParam(defaultValue = "WS01") String workshopId,
            Model model) {

        NotificationService selectedService;

        switch (channel) {
            case "sms":
                selectedService = smsNotificationService;
                break;

            case "web":
                selectedService = webNotificationService;
                break;

            default:
                selectedService = emailNotificationService;
                break;
        }

        String wsTitle = workshopService.getWorkshopTitle(workshopId);

        model.addAttribute("selectedChannel", channel);

        model.addAttribute(
                "adminNotiResult",
                selectedService.sendNotification(target, wsTitle));

        loadCommonData(model);

        return "lab5/workshop";
    }

    private void loadCommonData(Model model) {

        model.addAttribute(
                "workshops",
                workshopService.getAllWorkshops());

        model.addAttribute(
                "registrations",
                workshopService.getAllRegistrations());

        model.addAttribute(
                "maxSlots",
                workshopService.getMaxSlots());

        model.addAttribute("semester", currentSemester);
        model.addAttribute("organizer", organizerName);
    }
}