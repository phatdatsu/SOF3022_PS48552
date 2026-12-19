package poly.edu.lab5.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import poly.edu.lab5.model.Registration;
import poly.edu.lab5.model.Workshop;
import poly.edu.lab5.repository.WorkshopRepository;

import java.util.List;

@Service
public class WorkshopService {

    @Autowired
    private WorkshopRepository repository;

    @Autowired
    @Qualifier("maxRegistrationsPerWorkshop")
    private Integer maxSlots;

    @Autowired
    @Qualifier("defaultSuccessMessage")
    private String defaultSuccessMessage;

    public List<Workshop> getAllWorkshops() {
        return repository.findAllWorkshops();
    }

    public List<Registration> getAllRegistrations() {
        return repository.findAllRegistrations();
    }

    public int getMaxSlots() {
        return maxSlots;
    }

    public String getWorkshopTitle(String workshopId) {
        Workshop ws = repository.findWorkshopById(workshopId);

        return ws != null ? ws.getTitle() : workshopId;
    }

    public String registerWorkshop(
            String studentId,
            String studentName,
            String email,
            String workshopId) {

        Workshop ws = repository.findWorkshopById(workshopId);

        if (ws == null) {
            return "ERROR: Workshop không tồn tại!";
        }

        if (repository.isAlreadyRegistered(studentId, workshopId)) {
            return "ERROR: Sinh viên " + studentId
                    + " đã đăng ký workshop này trước đó!";
        }

        if (ws.getRegisteredCount() >= maxSlots) {
            return "ERROR: Workshop '" + ws.getTitle()
                    + "' đã đủ " + maxSlots + " chỗ tối đa!";
        }

        ws.setRegisteredCount(ws.getRegisteredCount() + 1);

        Registration registration = new Registration(
                studentId,
                studentName,
                email,
                ws.getId(),
                ws.getTitle());

        repository.saveRegistration(registration);

        return "SUCCESS: " + defaultSuccessMessage
                + " (" + ws.getTitle() + ")";
    }
}