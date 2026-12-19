package poly.edu.repository;
import poly.edu.entity.Booking;
import jakarta.persistence.LockModeType;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
public interface BookingRepository extends JpaRepository<Booking,Long> {
 List<Booking> findByAccount_UsernameOrderByIdDesc(String username);
@Query("select distinct b from Booking b join b.details d where d.consultant.id=:id order by b.id desc")
List<Booking> forConsultant(@Param("id") Integer id);
@Query("""
 select c.name,coalesce(sum(case when d.paid=true then d.price else 0 end),0),count(d.id),max(d.price),min(d.price),avg(d.price)
 from BookingDetail d join d.consultationPackage p join p.category c
 where d.booking.status<>'CANCELLED' group by c.name
 """)
List<Object[]> categoryReport();
@Query("""
 select a.username,a.fullname,count(distinct b.id),coalesce(sum(case when d.paid=true then d.price else 0 end),0),min(b.bookingDate),max(b.bookingDate)
 from BookingDetail d join d.booking b join b.account a where b.status<>'CANCELLED'
 group by a.username,a.fullname order by count(distinct b.id) desc
 """)
List<Object[]> customerReport(Pageable page);
@Query("""
 select c.id,c.fullName,c.specialty,count(d.id),coalesce(sum(case when d.paid=true then d.price else 0 end),0)
 from BookingDetail d join d.consultant c where d.booking.status<>'CANCELLED' group by c.id,c.fullName,c.specialty order by count(d.id) desc
 """)
List<Object[]> consultantReport();
}
