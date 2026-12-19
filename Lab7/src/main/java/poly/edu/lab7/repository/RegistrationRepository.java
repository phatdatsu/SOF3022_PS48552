package poly.edu.lab7.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import poly.edu.lab6.entity.Registration;
import poly.edu.lab7.projection.WorkshopReport;

@Repository("lab7RegistrationRepository")
public interface RegistrationRepository
        extends JpaRepository<Registration, Long> {

    List<Registration> findByEmailContainingIgnoreCase(
            String email);

    List<Registration> findByPaid(Boolean paid);

    List<Registration> findByWorkshop_Id(Long workshopId);

    List<Registration> findByRegisteredDate(LocalDate date);

    List<Registration> findByStudentNameContainingIgnoreCase(
            String keyword);

    // Bài 3
    @Query("""
            SELECT r FROM Lab6Registration r
            WHERE (:email IS NULL OR
                LOWER(r.email) LIKE
                LOWER(CONCAT('%', :email, '%')))
            AND (:paid IS NULL OR r.paid = :paid)
            AND (:workshopId IS NULL
                OR r.workshop.id = :workshopId)
            AND (:date IS NULL
                OR r.registeredDate = :date)
            AND (:keyword IS NULL OR
                LOWER(r.studentName) LIKE
                LOWER(CONCAT('%', :keyword, '%')))
            """)
    List<Registration> searchRegistrations(
            @Param("email") String email,
            @Param("paid") Boolean paid,
            @Param("workshopId") Long workshopId,
            @Param("date") LocalDate date,
            @Param("keyword") String keyword);

    // Bài 5
    @Query("""
            SELECT w.id AS workshopId,
                   w.title AS title,
                   w.topic AS topic,
                   COUNT(r.id) AS totalRegister,
                   SUM(CASE WHEN r.paid = true
                       THEN 1L ELSE 0L END) AS totalPaid,
                   SUM(CASE WHEN r.paid = false
                       THEN 1L ELSE 0L END) AS totalUnpaid,
                   SUM(CASE WHEN r.paid = true
                       THEN w.fee ELSE 0BD END) AS revenue
            FROM Lab6Workshop w
            LEFT JOIN w.registrations r
            GROUP BY w.id, w.title, w.topic
            ORDER BY COUNT(r.id) DESC
            """)
    List<WorkshopReport> getWorkshopReport();
}