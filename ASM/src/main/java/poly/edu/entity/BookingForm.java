package poly.edu.entity;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingForm {

    @NotBlank(message = "{val.booking.fullName.notBlank}")
    @Size(max=100)
    private String fullName;

    @NotBlank(message = "{val.booking.email.notBlank}")
    @Email(message = "{val.booking.email.invalid}")
    @Size(max=254)
    private String email;

    @NotBlank(message = "{val.booking.phone.notBlank}")
    @Pattern(regexp = "^[0-9]{10,11}$", message = "{val.booking.phone.pattern}")
    private String phone;

    @NotNull(message = "{val.booking.package.notNull}")
    private Integer consultationPackageId;

    @NotNull(message = "{val.booking.consultant.notNull}")
    private Integer consultantId;

    @NotNull(message = "{val.booking.date.notNull}")
    @FutureOrPresent(message = "{val.booking.date.futureOrPresent}")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate preferredDate;

    @NotBlank(message = "{val.booking.time.notBlank}")
    private String preferredTime;

    @Size(max = 255, message = "{val.booking.note.size}")
    private String note;
}
