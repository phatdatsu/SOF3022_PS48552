package poly.edu.repository;
import poly.edu.entity.Account;
import jakarta.persistence.LockModeType;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
public interface AccountRepository extends JpaRepository<Account,String> {
 Optional<Account> findByEmailIgnoreCase(String email);
List<Account> findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(String username,String email);
}
