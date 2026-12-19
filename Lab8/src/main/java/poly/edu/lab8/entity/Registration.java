package poly.edu.lab8.entity;

import java.time.LocalDate;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity(name = "Lab8Registration")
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

    @Column(name = "RegisteredDate")
    private LocalDate registeredDate;

    @Column(name = "Paid")
    private Boolean paid;

    @ManyToOne
    @JoinColumn(name = "WorkshopId")
    private Workshop workshop;
}