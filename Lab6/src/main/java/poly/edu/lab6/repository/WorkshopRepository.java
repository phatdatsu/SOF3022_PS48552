package poly.edu.lab6.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import poly.edu.lab6.entity.Workshop;

@Repository("lab6WorkshopRepository")
public interface WorkshopRepository
        extends JpaRepository<Workshop, Long> {

}
