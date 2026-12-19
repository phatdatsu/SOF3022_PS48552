package poly.edu.lab7.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import poly.edu.lab6.entity.Workshop;

@Repository("lab7WorkshopRepository")
public interface WorkshopRepository
        extends JpaRepository<Workshop, Long> {

    // Bài 1
    List<Workshop> findByTopic(String topic);

    @Query("""
            SELECT w FROM Lab6Workshop w
            WHERE (:active = true
                AND w.eventDate >= CURRENT_DATE)
            OR (:active = false
                AND (w.eventDate < CURRENT_DATE
                    OR w.eventDate IS NULL))
            """)
    List<Workshop> findByActive(
            @Param("active") Boolean active);

    List<Workshop> findByFeeBetween(
            BigDecimal min, BigDecimal max);

    List<Workshop> findByTitleContainingIgnoreCase(
            String keyword);

    List<Workshop> findByEventDateAfter(LocalDate date);

    // Bài 2
    @Query("""
            SELECT w FROM Lab6Workshop w
            WHERE (:keyword IS NULL OR
                LOWER(w.title) LIKE
                LOWER(CONCAT('%', :keyword, '%')))
            AND (:topic IS NULL OR w.topic = :topic)
            AND (:minFee IS NULL OR w.fee >= :minFee)
            AND (:maxFee IS NULL OR w.fee <= :maxFee)
            AND (
                :active IS NULL
                OR (:active = true
                    AND w.eventDate >= CURRENT_DATE)
                OR (:active = false
                    AND (w.eventDate < CURRENT_DATE
                        OR w.eventDate IS NULL))
            )
            """)
    List<Workshop> searchWorkshops(
            @Param("keyword") String keyword,
            @Param("topic") String topic,
            @Param("minFee") BigDecimal minFee,
            @Param("maxFee") BigDecimal maxFee,
            @Param("active") Boolean active);

    // Bài 4
    @Query("""
            SELECT w FROM Lab6Workshop w
            WHERE LOWER(w.title)
            LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    Page<Workshop> searchByTitle(
            @Param("keyword") String keyword,
            Pageable pageable);

    @Query("""
            SELECT DISTINCT w.topic
            FROM Lab6Workshop w
            ORDER BY w.topic
            """)
    List<String> findAllTopics();

    // Bài 6: Native SQL
    @Query(value = """
            SELECT w.WorkshopId, w.Title,
                   COUNT(r.RegistrationId) AS TotalRegister
            FROM Workshops w
            LEFT JOIN Registrations r
                ON w.WorkshopId = r.WorkshopId
            GROUP BY w.WorkshopId, w.Title
            ORDER BY TotalRegister DESC
            """, nativeQuery = true)
    List<Object[]> getTopWorkshopNative();

    // Bài 6: NamedQuery
    @Query(name = "Workshop.findActiveWorkshops")
    List<Workshop> findActiveWorkshops();
}