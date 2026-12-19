package poly.edu.lab6.service.impl;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import poly.edu.lab6.entity.Registration;
import poly.edu.lab6.repository.RegistrationRepository;
import poly.edu.lab6.service.RegistrationService;

import java.util.List;

@Service
public class RegistrationServiceImpl
        implements RegistrationService {

    private final RegistrationRepository repo;

    public RegistrationServiceImpl(
            RegistrationRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<Registration> all() {
        return repo.findAll();
    }

    @Override
    public Registration find(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Đăng ký không tồn tại"));
    }

    @Override
    public void save(Registration item) {
        repo.save(item);
    }

    @Override
    public void delete(Long id) {
        repo.deleteById(id);
    }
}