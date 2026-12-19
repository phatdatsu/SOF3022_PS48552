package poly.edu.lab8.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import poly.edu.lab8.entity.Workshop;

@Repository("lab8WorkshopRepository")
public interface WorkshopRepository
        extends JpaRepository<Workshop, Long> {
}