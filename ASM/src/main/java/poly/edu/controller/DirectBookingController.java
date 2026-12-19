package poly.edu.controller;

import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import poly.edu.entity.*;
import poly.edu.repository.*;
import poly.edu.service.BookingService;

@Controller
@RequestMapping("/booking")
public class DirectBookingController {
    private final BookingService service;
    private final ConsultationPackageRepository packages;
    private final ConsultantRepository consultants;

    public DirectBookingController(BookingService service, ConsultationPackageRepository packages,
                                   ConsultantRepository consultants) {
        this.service = service;
        this.packages = packages;
        this.consultants = consultants;
    }

    private String view(Model m) {
        m.addAttribute("packages", packages.findByActiveTrue());
        m.addAttribute("consultants", consultants.findByActiveTrue());
        m.addAttribute("timeSlots", BookingService.SLOTS);
        return "booking/form";
    }

    @GetMapping("/form")
    public String form(@RequestParam(required=false) Integer packageId,
                       @RequestAttribute("currentAccount") Account account, Model model) {
        if (!"STUDENT".equals(account.getRole())) return "redirect:/auth/access-denied";
        BookingForm form = new BookingForm();
        form.setFullName(account.getFullname());
        form.setEmail(account.getEmail());
        form.setConsultationPackageId(packageId);
        model.addAttribute("booking", form);
        return view(model);
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("booking") BookingForm form, BindingResult errors,
                       @RequestParam(required=false) MultipartFile attachmentFile,
                       @RequestAttribute("currentAccount") Account account, Model model,
                       RedirectAttributes flash) {
        if (!"STUDENT".equals(account.getRole())) return "redirect:/auth/access-denied";
        if (errors.hasErrors()) return view(model);
        try {
            byte[] pdf = null;
            if (attachmentFile != null && !attachmentFile.isEmpty()) {
                pdf = attachmentFile.getBytes();
                if (pdf.length < 5 || !new String(pdf, 0, 5, java.nio.charset.StandardCharsets.US_ASCII).equals("%PDF-"))
                    throw new IllegalArgumentException("Vui lòng chọn tài liệu PDF.");
            }
            var item = new BookingService.CartItem(form.getConsultationPackageId(),
                    form.getConsultantId(), form.getPreferredDate(), form.getPreferredTime());
            service.checkout(account.getUsername(), List.of(item), form.getNote(), form, pdf);
            flash.addFlashAttribute("message", "Đặt lịch thành công.");
            return "redirect:/booking/list";
        } catch (IllegalArgumentException | IOException ex) {
            model.addAttribute("error", ex instanceof IOException ? "Không đọc được tài liệu." : ex.getMessage());
            return view(model);
        }
    }

    @GetMapping("/attachment/{id}")
    public ResponseEntity<byte[]> download(@PathVariable Long id, @RequestAttribute("currentAccount") Account a) {
        Booking b = service.owned(id, a);
        if (b.getAttachment() == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=booking-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF).body(b.getAttachment());
    }
}
