package poly.edu.lab6.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import poly.edu.lab6.entity.Registration;
import poly.edu.lab6.entity.Workshop;
import poly.edu.lab6.service.RegistrationService;
import poly.edu.lab6.service.WorkshopService;

@Controller("lab6RegistrationController")
@RequestMapping("/lab6/registration")
public class RegistrationController {

    private final RegistrationService service;

    private final WorkshopService workshops;

    public RegistrationController(
            RegistrationService service,
            WorkshopService workshops) {

        this.service = service;
        this.workshops = workshops;
    }

    // Hiển thị danh sách và chọn sửa
    @GetMapping
    public String index(
            @RequestParam(required = false) Long edit,
            Model model) {

        Registration item;

        if (edit == null) {
            item = new Registration();
        } else {
            item = service.find(edit);
        }

        model.addAttribute("item", item);

        model.addAttribute(
                "items", service.all());

        model.addAttribute(
                "workshops", workshops.all());

        return "lab6/registration/index";
    }

    // Thêm mới hoặc cập nhật đăng ký
    @PostMapping("/save")
    public String save(
            @ModelAttribute Registration item,
            @RequestParam Long workshopId,
            RedirectAttributes flash) {

        if (item.getStudentName() == null
                || item.getStudentName().isBlank()
                || item.getEmail() == null
                || !item.getEmail().matches(
                        "[^@\\s]+@[^@\\s]+\\.[^@\\s]+")
                || item.getPhone() == null
                || item.getPhone().isBlank()
                || item.getRegisteredDate() == null
                || item.getPaid() == null) {

            flash.addFlashAttribute(
                    "error", "Dữ liệu không hợp lệ!");

            return "redirect:/lab6/registration";
        }

        if (item.getId() != null) {
            service.find(item.getId());
        }

        // Tìm workshop theo khóa ngoại
        Workshop workshop = workshops.find(workshopId);

        // Thiết lập quan hệ ManyToOne
        item.setWorkshop(workshop);

        service.save(item);

        flash.addFlashAttribute(
                "message", "Lưu đăng ký thành công!");

        return "redirect:/lab6/registration";
    }

    // Xóa đăng ký
    @PostMapping("/delete/{id}")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes flash) {

        service.delete(id);

        flash.addFlashAttribute(
                "message", "Xóa đăng ký thành công!");

        return "redirect:/lab6/registration";
    }
}