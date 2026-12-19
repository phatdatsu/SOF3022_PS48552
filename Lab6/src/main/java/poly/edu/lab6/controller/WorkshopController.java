package poly.edu.lab6.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import poly.edu.lab6.entity.Workshop;
import poly.edu.lab6.service.WorkshopService;

import java.util.Set;

@Controller("lab6WorkshopController")
@RequestMapping("/lab6/workshop")
public class WorkshopController {

    private final WorkshopService service;

    public WorkshopController(WorkshopService service) {
        this.service = service;
    }

    // Hiển thị, sắp xếp, phân trang và chọn sửa
    @GetMapping
    public String index(
            @RequestParam(defaultValue = "0") int p,
            @RequestParam(defaultValue = "title") String sort,
            @RequestParam(defaultValue = "asc") String dir,
            @RequestParam(required = false) Long edit,
            Model model) {

        // Kiểm tra thuộc tính sắp xếp hợp lệ
        Set<String> allowedFields = Set.of(
                "title",
                "topic",
                "fee",
                "eventDate",
                "capacity");

        if (!allowedFields.contains(sort)) {
            sort = "title";
        }

        dir = "desc".equals(dir) ? "desc" : "asc";

        // Sắp xếp dữ liệu
        Sort order = Sort.by(
                Sort.Direction.fromString(dir),
                sort).and(Sort.by("id"));

        // Mỗi trang hiển thị 4 workshop
        Pageable pageable = PageRequest.of(
                Math.max(0, p),
                4,
                order);

        Page<Workshop> page = service.page(pageable);

        // Xử lý khi số trang vượt quá giới hạn
        if (p >= page.getTotalPages() && p > 0) {

            int lastPage = Math.max(
                    0, page.getTotalPages() - 1);

            page = service.page(
                    PageRequest.of(lastPage, 4, order));
        }

        // Nếu có edit thì lấy workshop cần sửa
        Workshop item;

        if (edit == null) {
            item = new Workshop();
        } else {
            item = service.find(edit);
        }

        model.addAttribute("item", item);
        model.addAttribute("page", page);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);

        return "lab6/workshop/index";
    }

    // Thêm mới hoặc cập nhật
    @PostMapping("/save")
    public String save(
            @ModelAttribute Workshop item,
            RedirectAttributes flash) {

        if (item.getTitle() == null
                || item.getTitle().isBlank()
                || item.getTopic() == null
                || item.getTopic().isBlank()
                || item.getFee() == null
                || item.getFee().signum() < 0
                || item.getEventDate() == null
                || item.getCapacity() == null
                || item.getCapacity() < 1) {

            flash.addFlashAttribute(
                    "error", "Dữ liệu không hợp lệ!");

            return "redirect:/lab6/workshop";
        }

        // Kiểm tra workshop tồn tại khi cập nhật
        if (item.getId() != null) {
            service.find(item.getId());
        }

        service.save(item);

        flash.addFlashAttribute(
                "message", "Lưu workshop thành công!");

        return "redirect:/lab6/workshop";
    }

    // Xóa workshop
    @PostMapping("/delete/{id}")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes flash) {

        try {

            service.delete(id);

            flash.addFlashAttribute(
                    "message", "Xóa workshop thành công!");

        } catch (DataIntegrityViolationException e) {

            flash.addFlashAttribute(
                    "error",
                    "Không thể xóa workshop đã có người đăng ký!");
        }

        return "redirect:/lab6/workshop";
    }
}
