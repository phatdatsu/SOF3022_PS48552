package poly.edu.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
@Getter @Setter @Entity @Table(name="Accounts")
public class Account {
    @Id @Column(name="Username",length=50) private String username;
@Column(name="Password") private String password;
@Column(name="Fullname") private String fullname;
@Column(name="Email") private String email;
@Column(name="Role") private String role;
@Column(name="Active") private Boolean active = true;
@ManyToOne @JoinColumn(name="ConsultantId") private Consultant consultant;
@OneToMany(mappedBy="account") private List<Booking> bookings = new ArrayList<>();
}
