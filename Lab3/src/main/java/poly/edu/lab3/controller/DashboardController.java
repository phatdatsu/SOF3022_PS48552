package poly.edu.lab3.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class DashboardController {

    public record Dashboard(String storeName, String description, int productCount,
                            int todayOrders, long todayRevenue,
                            LocalDateTime updatedAt, String adminName) {}

    public record Product(String code, String name, String image, long price,
                          int stock, String status, String groupCode, String groupName) {}

    public record Order(String code, String customer, LocalDateTime orderDate,
                        long total, String status, String payment) {}

    @GetMapping("/lab3/dashboard")
    public String dashboard(Model model) {
        Dashboard dashboard = new Dashboard("Poly Store", "Hệ thống quản lý bán hàng trực tuyến",
                128, 12, 15750000, LocalDateTime.now(), "Quản trị viên");

        List<Product> products = sampleProducts();
        List<Order> orders = List.of(
                new Order("DH001", "Nguyễn Văn An", LocalDateTime.now().minusHours(1), 15990000, "NEW", "COD"),
                new Order("DH002", "Trần Thị Bình", LocalDateTime.now().minusHours(3), 390000, "CONFIRMED", "Chuyển khoản"),
                new Order("DH003", "Lê Minh Cường", LocalDateTime.now().minusDays(1), 3290000, "SHIPPING", "COD"),
                new Order("DH004", "Phạm Thu Hà", LocalDateTime.now().minusDays(2), 2190000, "DONE", "Ví điện tử"),
                new Order("DH005", "Đỗ Quốc Huy", LocalDateTime.now().minusDays(2), 890000, "CANCELLED", "Chuyển khoản")
        );

        model.addAttribute("dashboard", dashboard);
        model.addAttribute("products", products);
        model.addAttribute("orders", orders);
        return "lab3/dashboard";
    }

    @GetMapping("/lab3/products/{code}")
    public String detail(@PathVariable String code, Model model) {
        model.addAttribute("code", code);
        return "lab3/product-detail";
    }

    @GetMapping("/lab3/products")
    public String filter(@RequestParam(defaultValue = "ALL") String group, Model model) {
        model.addAttribute("group", group);
        return "lab3/product-filter";
    }

    private List<Product> sampleProducts() {
        return List.of(
                new Product("SP001", "Laptop ASUS Vivobook", "laptop.svg", 15990000, 8, "Còn hàng", "LAP", "Laptop"),
                new Product("SP002", "Chuột Logitech M331", "mouse.svg", 390000, 2, "Sắp hết hàng", "PK", "Phụ kiện"),
                new Product("SP003", "Bàn phím cơ DareU", "keyboard.svg", 890000, 0, "Hết hàng", "PK", "Phụ kiện"),
                new Product("SP004", "Màn hình Samsung 24 inch", "monitor.svg", 3290000, 15, "Còn hàng", "MAN", "Màn hình"),
                new Product("SP005", "Tai nghe Sony", "headphone.svg", 2190000, 4, "Còn hàng", "PK", "Phụ kiện"),
                new Product("SP006", "MacBook Air M2", "laptop.svg", 22990000, 3, "Sắp hết hàng", "LAP", "Laptop")
        );
    }
}
