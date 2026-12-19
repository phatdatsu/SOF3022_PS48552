package poly.edu.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
@Getter @Setter @Entity @Table(name="Bookings")
public class Booking {
    @Column(name="ContactName") private String contactName;
    @Column(name="ContactEmail") private String contactEmail;
    @Column(name="Phone") private String phone;
    @Column(name="Attachment", columnDefinition="varbinary(max)") private byte[] attachment;
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="Id") private Long id;
@ManyToOne(optional=false) @JoinColumn(name="Username") private Account account;
@Column(name="BookingDate") private LocalDate bookingDate;
@Column(name="Status") private String status;
@Column(name="Note") private String note;
@OneToMany(mappedBy="booking",cascade=CascadeType.ALL,orphanRemoval=true) private List<BookingDetail> details = new ArrayList<>();
public BigDecimal getTotal(){return details.stream().map(BookingDetail::getPrice).reduce(BigDecimal.ZERO,BigDecimal::add);}
}
