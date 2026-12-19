package poly.edu.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
@Getter @Setter @Entity @Table(name="ConsultationPackages")
public class ConsultationPackage {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="Id") private Integer id;
@Column(name="Name") private String name;
@Column(name="Image") private String image = "pkg-study.svg";
@Column(name="Price",precision=18,scale=2) private BigDecimal price;
@Column(name="Duration") private Integer duration;
@Column(name="Description") private String description;
@Column(name="Active") private Boolean active = true;
@ManyToOne(optional=false) @JoinColumn(name="CategoryId") private ConsultationCategory category;
public String getCategoryId(){return category==null?null:category.getId();}
public String getCategoryName(){return category==null?"":category.getName();}
public String getConsultantName(){return "Chọn chuyên viên khi đặt lịch";}
}
