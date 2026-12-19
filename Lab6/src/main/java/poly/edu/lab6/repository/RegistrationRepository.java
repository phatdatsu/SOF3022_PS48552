package poly.edu.lab6.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import poly.edu.lab6.entity.Registration;

@Repository("lab6RegistrationRepository")
public interface RegistrationRepository
        extends JpaRepository<Registration, Long> {

}