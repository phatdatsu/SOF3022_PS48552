package poly.edu.repository;
import poly.edu.entity.BookingDetail;
import jakarta.persistence.LockModeType;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
public interface BookingDetailRepository extends JpaRepository<BookingDetail,Long> {
 List<BookingDetail> findByBooking_Id(Long id);
List<BookingDetail> findByConsultant_Id(Integer id);
List<BookingDetail> findByConsultationPackage_Id(Integer id);
List<BookingDetail> findByPaid(Boolean paid);
List<BookingDetail> findByPreferredDate(LocalDate date);
boolean existsByConsultant_IdAndPreferredDateAndPreferredTimeAndBooking_StatusNot(Integer id,LocalDate date,String time,String status);
}
