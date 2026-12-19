package poly.edu.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
@Getter @Setter @Entity @Table(name="BookingDetails")
public class BookingDetail {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="Id") private Long id;
@ManyToOne(optional=false) @JoinColumn(name="BookingId") private Booking booking;
@ManyToOne(optional=false) @JoinColumn(name="PackageId") private ConsultationPackage consultationPackage;
@ManyToOne(optional=false) @JoinColumn(name="ConsultantId") private Consultant consultant;
@Column(name="Price",precision=18,scale=2) private BigDecimal price;
@Column(name="PreferredDate") private LocalDate preferredDate;
@Column(name="PreferredTime") private String preferredTime;
@Column(name="Paid") private Boolean paid = false;
}
