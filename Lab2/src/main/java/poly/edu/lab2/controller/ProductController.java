package poly.edu.lab2.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import poly.edu.lab2.model.Product;

@Controller
public class ProductController {

    // LAB 2 - BAI 2: @PathVariable, @RequestParam va Optional
    @GetMapping("/products/search/{categoryId}")
    public String search(@PathVariable String categoryId,
                         @RequestParam(defaultValue = "") String keyword,
                         @RequestParam Optional<Integer> page,
                         @RequestParam Optional<Integer> size,
                         Model model) {
        int currentPage = Math.max(0, page.orElse(0));
        int pageSize = Math.max(1, size.orElse(5));

        model.addAttribute("categoryId", categoryId);
        model.addAttribute("keyword", keyword);
        model.addAttribute("page", currentPage);
        model.addAttribute("size", pageSize);
        model.addAttribute("searchMessage", "Đang tìm sản phẩm thuộc loại " + categoryId
                + ", từ khóa " + (keyword.isBlank() ? "(không có)" : keyword)
                + ", trang " + currentPage + ", kích thước trang " + pageSize);
        return "lab2/search";
    }

    // LAB 2 - BAI 3: hien thi form
    @GetMapping("/products/new")
    public String showForm(Model model) {
        model.addAttribute("product", new Product());
        return "lab2/product-form";
    }

    // LAB 2 - BAI 3: nhan toan bo form bang @ModelAttribute
    @PostMapping("/products/create")
    public String create(@ModelAttribute Product product, Model model) {
        String error = null;
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            error = "Tên sản phẩm không được để trống.";
        } else if (product.getPrice() <= 0) {
            error = "Giá sản phẩm phải lớn hơn 0.";
        } else if (product.getQuantity() < 0) {
            error = "Số lượng không được nhỏ hơn 0.";
        }

        if (error != null) {
            model.addAttribute("errorMessage", error);
        } else {
            model.addAttribute("successMessage", "Nhận dữ liệu sản phẩm thành công.");
            model.addAttribute("total", product.getTotal());
        }
        model.addAttribute("product", product);
        return "lab2/product-result";
    }

    // LAB 2 - BAI 4: danh sach loai san pham duoc chia se bang @ModelAttribute
    @ModelAttribute("categories")
    public List<String> categories() {
        return List.of("Điện tử", "Phụ kiện", "Gia dụng");
    }

    @GetMapping("/products/dashboard")
    public String dashboard(Model model) {
        List<Product> products = sampleProducts();
        model.addAttribute("message", "Chào mừng bạn đến với hệ thống quản lý sản phẩm!");
        model.addAttribute("featuredProduct", products.get(0));
        model.addAttribute("products", products);
        model.addAttribute("totalProducts", products.size());
        double totalInventory = 0;
        for (Product product : products) {
            totalInventory += product.getTotal();
        }
        model.addAttribute("totalInventory", totalInventory);
        return "lab2/product-dashboard";
    }

    @GetMapping("/products/list")
    public String listProducts(Model model) {
        model.addAttribute("products", sampleProducts());
        return "lab2/product-list";
    }

    private List<Product> sampleProducts() {
        List<Product> products = new ArrayList<>();
        products.add(new Product("SP01", "Laptop ASUS", 15000000, 5, "Điện tử", true));
        products.add(new Product("SP02", "Chuột không dây", 250000, 20, "Phụ kiện", true));
        products.add(new Product("SP03", "Bàn phím cơ", 650000, 12, "Phụ kiện", true));
        products.add(new Product("SP04", "Màn hình Samsung", 3200000, 7, "Điện tử", true));
        products.add(new Product("SP05", "Tai nghe Sony", 850000, 10, "Phụ kiện", false));
        return products;
    }
}
