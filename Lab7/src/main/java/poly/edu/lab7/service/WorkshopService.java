package poly.edu.lab7.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;

import poly.edu.lab6.entity.Workshop;

public interface WorkshopService {

    List<Workshop> findAll();

    List<Workshop> findByTopic(String topic);

    List<Workshop> findByActive(Boolean active);

    List<Workshop> findByFeeBetween(
            BigDecimal min, BigDecimal max);

    List<Workshop> findByTitle(String keyword);

    List<Workshop> findByEventDateAfter(LocalDate date);

    List<Workshop> search(
            String keyword,
            String topic,
            BigDecimal minFee,
            BigDecimal maxFee,
            Boolean active);

    Page<Workshop> searchPage(
            String keyword,
            int page,
            String sortBy,
            String direction);

    List<String> findAllTopics();

    List<Workshop> findActiveWorkshops();
}