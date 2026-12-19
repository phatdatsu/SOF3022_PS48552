package poly.edu.lab6.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
@Entity(name = "Lab6Registration")
@Table(name = "Registrations")
public class Registration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "RegistrationId")
    private Long id;

    @Column(name = "StudentName")
    private String studentName;

    @Column(name = "Email")
    private String email;

    @Column(name = "Phone")
    private String phone;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "RegisteredDate")
    private LocalDate registeredDate;

    @Column(name = "Paid")
    private Boolean paid;

    @ManyToOne(optional = false)
    @JoinColumn(name = "WorkshopId", nullable = false)
    private Workshop workshop;
}