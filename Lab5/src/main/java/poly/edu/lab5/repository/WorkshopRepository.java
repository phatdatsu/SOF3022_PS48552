package poly.edu.lab5.repository;

import org.springframework.stereotype.Repository;
import poly.edu.lab5.model.Registration;
import poly.edu.lab5.model.Workshop;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class WorkshopRepository {

    private final Map<String, Workshop> workshops = new LinkedHashMap<>();

    private final List<Registration> registrations = new ArrayList<>();

    public WorkshopRepository() {
        workshops.put("WS01",
                new Workshop(
                        "WS01",
                        "Spring Boot & Microservices Thực Chiến",
                        "ThS. Nguyễn Văn A",
                        "15/12/2026",
                        1));

        workshops.put("WS02",
                new Workshop(
                        "WS02",
                        "Ứng dụng AI & RAG trong Kiểm thử Phần mềm",
                        "TS. Trần Thị B",
                        "18/12/2026",
                        2));

        workshops.put("WS03",
                new Workshop(
                        "WS03",
                        "Kỹ năng Phỏng vấn Java Backend Developer",
                        "Anh Lê Văn C (Tech Lead)",
                        "22/12/2026",
                        3));
    }

    public List<Workshop> findAllWorkshops() {
        return new ArrayList<>(workshops.values());
    }

    public Workshop findWorkshopById(String id) {
        return workshops.get(id);
    }

    public void saveRegistration(Registration registration) {
        registrations.add(registration);
    }

    public List<Registration> findAllRegistrations() {
        return registrations;
    }

    public boolean isAlreadyRegistered(
            String studentId, String workshopId) {

        return registrations.stream().anyMatch(r -> r.getStudentId().equalsIgnoreCase(studentId)
                && r.getWorkshopId().equals(workshopId));
    }
}