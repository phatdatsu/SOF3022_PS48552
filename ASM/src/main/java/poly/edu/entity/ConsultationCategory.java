package poly.edu.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
@Getter @Setter @Entity @Table(name="ConsultationCategories")
public class ConsultationCategory {
    @Id @Column(name="Id", length=20) private String id;
@Column(name="Name", length=100, nullable=false) private String name;
@OneToMany(mappedBy="category") private List<ConsultationPackage> packages = new ArrayList<>();
}
