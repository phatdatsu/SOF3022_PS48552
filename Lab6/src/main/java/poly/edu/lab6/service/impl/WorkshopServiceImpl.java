package poly.edu.lab6.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import poly.edu.lab6.entity.Workshop;
import poly.edu.lab6.repository.WorkshopRepository;
import poly.edu.lab6.service.WorkshopService;

import java.util.List;

@Service
public class WorkshopServiceImpl implements WorkshopService {

    private final WorkshopRepository repo;

    public WorkshopServiceImpl(WorkshopRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<Workshop> all() {
        return repo.findAll();
    }

    @Override
    public Workshop find(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Workshop không tồn tại"));
    }

    @Override
    public void save(Workshop item) {
        repo.save(item);
    }

    @Override
    public void delete(Long id) {
        repo.deleteById(id);
    }

    @Override
    public Page<Workshop> page(Pageable pageable) {
        return repo.findAll(pageable);
    }
}