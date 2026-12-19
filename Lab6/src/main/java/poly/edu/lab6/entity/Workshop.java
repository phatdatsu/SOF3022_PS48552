package poly.edu.lab6.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity(name = "Lab6Workshop")
@Table(name = "Workshops")
@NamedQuery(name = "Workshop.findActiveWorkshops", query = """
        SELECT w FROM Lab6Workshop w
        WHERE w.eventDate >= CURRENT_DATE
        """)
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

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "EventDate")
    private LocalDate eventDate;

    @Column(name = "Capacity")
    private Integer capacity;

    @OneToMany(mappedBy = "workshop")
    private List<Registration> registrations = new ArrayList<>();

    @Transient
    public boolean isActive() {
        return eventDate != null
                && !eventDate.isBefore(LocalDate.now());
    }
}