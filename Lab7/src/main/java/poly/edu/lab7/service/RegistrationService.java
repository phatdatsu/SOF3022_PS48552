package poly.edu.lab7.service;

import java.time.LocalDate;
import java.util.List;

import poly.edu.lab6.entity.Registration;

public interface RegistrationService {

    List<Registration> findAll();

    List<Registration> findByEmail(String email);

    List<Registration> findByPaid(Boolean paid);

    List<Registration> findByWorkshop(Long id);

    List<Registration> findByDate(LocalDate date);

    List<Registration> findByStudentName(String keyword);

    List<Registration> search(
            String email,
            Boolean paid,
            Long workshopId,
            LocalDate date,
            String keyword);
}