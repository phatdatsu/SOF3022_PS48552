package poly.edu.lab2.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class RequestDemoController {

    @GetMapping("/request-demo/products")
    public String listProducts(HttpServletRequest request, Model model) {
        showRequestInfo(request, model, "listProducts");
        return "lab2/request-result";
    }

    @PostMapping("/request-demo/add")
    public String addProduct(HttpServletRequest request, Model model) {
        showRequestInfo(request, model, "addProduct");
        return "lab2/request-result";
    }

    @GetMapping("/request-demo/search")
    public String searchProducts(HttpServletRequest request, Model model,
                                 @RequestParam(defaultValue = "") String keyword) {
        showRequestInfo(request, model, "searchProducts");
        model.addAttribute("detail", "Từ khóa tìm kiếm: " + keyword);
        return "lab2/request-result";
    }

    @GetMapping("/request-demo/product/{id}")
    public String productById(@PathVariable String id,
                              HttpServletRequest request, Model model) {
        showRequestInfo(request, model, "productById");
        model.addAttribute("detail", "Mã sản phẩm trên URL: " + id);
        return "lab2/request-result";
    }

    private void showRequestInfo(HttpServletRequest request, Model model, String methodName) {
        model.addAttribute("requestMethod", request.getMethod());
        model.addAttribute("requestUrl", request.getRequestURI());
        model.addAttribute("controllerMethod", methodName);
    }
}
