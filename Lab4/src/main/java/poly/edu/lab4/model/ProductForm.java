package poly.edu.lab4.model;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductForm {

    @NotBlank(message = "{val.id.notblank}")
    private String id;

    @NotBlank(message = "{val.name.notblank}")
    private String name;

    @NotNull(message = "{val.price.notnull}")
    @Positive(message = "{val.price.positive}")
    private Double price;

    @NotNull(message = "{val.quantity.notnull}")
    @Min(value = 0, message = "{val.quantity.min}")
    private Integer quantity;

    @NotNull(message = "{val.date.notnull}")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date importDate;

    private Boolean available = true;

    @NotBlank(message = "{val.category.notblank}")
    private String categoryId;

    private String image = "default.png";

    @Size(max = 200, message = "{val.desc.size}")
    private String description;

    @Email(message = "{val.email.format}")
    private String managerEmail;
}