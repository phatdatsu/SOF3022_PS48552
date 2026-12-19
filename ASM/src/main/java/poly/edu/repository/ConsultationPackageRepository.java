package poly.edu.repository;
import poly.edu.entity.ConsultationPackage;
import jakarta.persistence.LockModeType;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
public interface ConsultationPackageRepository extends JpaRepository<ConsultationPackage,Integer> {
 List<ConsultationPackage> findByCategory_Id(String id);
List<ConsultationPackage> findByActiveTrue();
List<ConsultationPackage> findByPriceBetween(BigDecimal min,BigDecimal max);
List<ConsultationPackage> findByNameContainingIgnoreCase(String keyword);
@Query("""
 select p from ConsultationPackage p where
 (:keyword = '' or lower(p.name) like lower(concat('%',:keyword,'%')))
 and (:category = '' or p.category.id=:category)
 and (:min is null or p.price>=:min) and (:max is null or p.price<=:max)
 and (:active is null or p.active=:active)
 """)
Page<ConsultationPackage> search(@Param("keyword") String keyword,@Param("category") String category,@Param("min") BigDecimal min,@Param("max") BigDecimal max,@Param("active") Boolean active, Pageable pageable);
@Query(value="SELECT TOP 6 p.* FROM ConsultationPackages p LEFT JOIN BookingDetails d ON d.PackageId=p.Id WHERE p.Active=1 GROUP BY p.Id,p.Name,p.Image,p.Price,p.Duration,p.Description,p.Active,p.CategoryId ORDER BY COUNT(d.Id) DESC,p.Id DESC",nativeQuery=true)
List<ConsultationPackage> popular();
}
