package poly.edu.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
@Getter @Setter @Entity @Table(name="Consultants")
public class Consultant {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="Id") private Integer id;
@Column(name="FullName") private String fullName;
@Column(name="Email") private String email;
@Column(name="Specialty") private String specialty;
@Column(name="Active") private Boolean active = true;
}
