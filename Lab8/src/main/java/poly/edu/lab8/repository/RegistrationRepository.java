package poly.edu.lab8.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import poly.edu.lab8.entity.Registration;

@Repository("lab8RegistrationRepository")
public interface RegistrationRepository
        extends JpaRepository<Registration, Long> {

    long countByWorkshop_Id(Long workshopId);
}