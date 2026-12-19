package poly.edu.lab8.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity(name = "Lab8Workshop")
@Table(name = "Workshops")
public class Workshop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "WorkshopId")
    private Long id;

    @Column(name = "Title")
    private String title;

    @Column(name = "Topic")
    private String topic;

    @Column(name = "Fee")
    private BigDecimal fee;

    @Column(name = "EventDate")
    private LocalDate eventDate;

    @Column(name = "Capacity")
    private Integer capacity;
}