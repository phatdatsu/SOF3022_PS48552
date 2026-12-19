package poly.edu.lab6.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import poly.edu.lab6.entity.Workshop;

import java.util.List;

public interface WorkshopService {

    List<Workshop> all();

    Workshop find(Long id);

    void save(Workshop item);

    void delete(Long id);

    Page<Workshop> page(Pageable pageable);
}
