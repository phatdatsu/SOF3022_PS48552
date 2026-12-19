package poly.edu.lab4.controller; // Giữ dòng package VS Code tự sinh

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import poly.edu.lab4.model.ProductForm;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/lab4")
public class Lab4ProductController {

    @Autowired
    private MessageSource messageSource;

    @ModelAttribute("categories")
    public Map<String, String> getCategories() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("LT", "Laptop");
        map.put("DT", "Điện thoại / Smartphone");
        map.put("PK", "Phụ kiện / Accessories");
        return map;
    }

    @GetMapping({ "", "/home" })
    public String home() {
        return "lab4/admin/home";
    }

    @GetMapping("/about")
    public String about() {
        return "lab4/admin/about";
    }

    @GetMapping("/product/form")
    public String showForm(Model model) {
        ProductForm defaultProduct = new ProductForm(
                "SP001",
                "MacBook Air M3",
                27500000.0,
                15,
                new Date(),
                true,
                "LT",
                "default.png",
                "Laptop mỏng nhẹ phục vụ học tập và lập trình",
                "manager@fpt.edu.vn");
        model.addAttribute("product", defaultProduct);
        return "lab4/product/form";
    }

    @PostMapping("/product/save")
    public String save(@Valid @ModelAttribute("product") ProductForm form,
            BindingResult result,
            @RequestParam("imageFile") MultipartFile file,
            Model model) {
        if (result.hasErrors()) {
            String errorMsg = messageSource.getMessage(
                    "msg.invalid", null, LocaleContextHolder.getLocale());
            model.addAttribute("globalError", errorMsg);
            return "lab4/product/form";
        }

        if (file != null && !file.isEmpty()) {
            try {
                Path uploadDir = Paths.get("uploads");
                if (!Files.exists(uploadDir)) {
                    Files.createDirectories(uploadDir);
                }
                String fileName = file.getOriginalFilename();
                Files.copy(file.getInputStream(), uploadDir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
                form.setImage(fileName);
                model.addAttribute("isUploaded", true);
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else if (form.getImage() == null || form.getImage().isBlank()) {
            form.setImage("default.png");
        }

        String successMsg = messageSource.getMessage(
                "msg.valid", null, LocaleContextHolder.getLocale());
        model.addAttribute("globalSuccess", successMsg);
        model.addAttribute("savedProduct", form);

        return "lab4/product/form";
    }
}