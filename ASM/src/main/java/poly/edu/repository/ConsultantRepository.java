package poly.edu.repository;
import poly.edu.entity.Consultant;
import jakarta.persistence.LockModeType;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
public interface ConsultantRepository extends JpaRepository<Consultant,Integer> {
 List<Consultant> findByActiveTrue();
List<Consultant> findBySpecialtyContainingIgnoreCase(String specialty);
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("select c from Consultant c where c.id=:id")
Optional<Consultant> lockById(@Param("id") Integer id);
}
