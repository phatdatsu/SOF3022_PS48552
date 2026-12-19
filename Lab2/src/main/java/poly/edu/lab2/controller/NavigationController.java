package poly.edu.lab2.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class NavigationController {

    @GetMapping("/navigation/success")
    public String success(Model model) {
        model.addAttribute("message", "Thao tác đã được thực hiện thành công!");
        return "lab2/success";
    }

    @GetMapping("/navigation/forward")
    public String forward() {
        return "forward:/navigation/forward-target";
    }

    @GetMapping("/navigation/forward-target")
    public String forwardTarget(Model model) {
        model.addAttribute("message", "Request đã được forward đến URL xử lý đích.");
        return "lab2/success";
    }

    @PostMapping("/navigation/add-success")
    public String addSuccess() {
        // Mô phỏng thêm sản phẩm thành công, sau đó redirect về danh sách.
        return "redirect:/products/list";
    }

    @GetMapping("/navigation/status")
    @ResponseBody
    public String status() {
        return "Hệ thống đang hoạt động bình thường!";
    }

    @GetMapping("/navigation/compare")
    public String compare() {
        return "lab2/navigation-comparison";
    }
}
