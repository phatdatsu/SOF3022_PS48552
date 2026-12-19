package poly.edu.lab5.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Registration {
    private String studentId;
    private String studentName;
    private String email;
    private String workshopId;
    private String workshopTitle;
    private String registeredAt;

    public Registration(String studentId, String studentName,
            String email, String workshopId,
            String workshopTitle) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.email = email;
        this.workshopId = workshopId;
        this.workshopTitle = workshopTitle;

        this.registeredAt = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
    }

    public String getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getEmail() {
        return email;
    }

    public String getWorkshopId() {
        return workshopId;
    }

    public String getWorkshopTitle() {
        return workshopTitle;
    }

    public String getRegisteredAt() {
        return registeredAt;
    }
}