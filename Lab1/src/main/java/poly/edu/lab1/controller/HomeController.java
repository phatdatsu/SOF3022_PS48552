
package poly.edu.lab1.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private void addCommonData(Model model) {
        model.addAttribute("appName", "Product Portal");
        model.addAttribute("subject", "SOF3022 - Spring Boot MVC");
        model.addAttribute("semester", "Summer 2026");
    }

    @GetMapping({ "/", "/home/index" })
    public String index(Model model) {
        addCommonData(model);
        model.addAttribute("message",
                "Chào mừng bạn đến với hệ thống quản lý sản phẩm");

        return "lab1/index";
    }

    @GetMapping("/home/about")
    public String about(Model model) {
        addCommonData(model);
        model.addAttribute("message",
                "Giới thiệu hệ thống Product Portal");

        return "lab1/about";
    }

    @GetMapping("/home/help")
    public String help(Model model) {
        addCommonData(model);
        model.addAttribute("message",
                "Đây là trang hỗ trợ của hệ thống quản lý sản phẩm");

        return "lab1/help";
    }
}
