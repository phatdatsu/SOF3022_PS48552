package poly.edu.lab7.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import poly.edu.lab6.entity.Registration;
import poly.edu.lab7.repository.RegistrationRepository;
import poly.edu.lab7.service.RegistrationService;

@Service("lab7RegistrationService")
public class RegistrationServiceImpl
        implements RegistrationService {

    private final RegistrationRepository repository;

    public RegistrationServiceImpl(
            RegistrationRepository repository) {

        this.repository = repository;
    }

    @Override
    public List<Registration> findAll() {
        return repository.findAll();
    }

    @Override
    public List<Registration> findByEmail(String email) {
        return repository.findByEmailContainingIgnoreCase(email);
    }

    @Override
    public List<Registration> findByPaid(Boolean paid) {
        return repository.findByPaid(paid);
    }

    @Override
    public List<Registration> findByWorkshop(Long id) {
        return repository.findByWorkshop_Id(id);
    }

    @Override
    public List<Registration> findByDate(LocalDate date) {
        return repository.findByRegisteredDate(date);
    }

    @Override
    public List<Registration> findByStudentName(String keyword) {
        return repository
                .findByStudentNameContainingIgnoreCase(keyword);
    }

    @Override
    public List<Registration> search(
            String email,
            Boolean paid,
            Long workshopId,
            LocalDate date,
            String keyword) {

        return repository.searchRegistrations(
                normalize(email),
                paid,
                workshopId,
                date,
                normalize(keyword));
    }

    private String normalize(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }
}