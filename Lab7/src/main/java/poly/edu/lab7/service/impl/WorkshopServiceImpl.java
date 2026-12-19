package poly.edu.lab7.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import poly.edu.lab6.entity.Workshop;
import poly.edu.lab7.repository.WorkshopRepository;
import poly.edu.lab7.service.WorkshopService;

@Service("lab7WorkshopService")
public class WorkshopServiceImpl implements WorkshopService {

    private final WorkshopRepository repository;

    public WorkshopServiceImpl(WorkshopRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Workshop> findAll() {
        return repository.findAll();
    }

    @Override
    public List<Workshop> findByTopic(String topic) {
        return repository.findByTopic(topic);
    }

    @Override
    public List<Workshop> findByActive(Boolean active) {
        return repository.findByActive(active);
    }

    @Override
    public List<Workshop> findByFeeBetween(
            BigDecimal min, BigDecimal max) {

        return repository.findByFeeBetween(min, max);
    }

    @Override
    public List<Workshop> findByTitle(String keyword) {
        return repository.findByTitleContainingIgnoreCase(keyword);
    }

    @Override
    public List<Workshop> findByEventDateAfter(LocalDate date) {
        return repository.findByEventDateAfter(date);
    }

    @Override
    public List<Workshop> search(
            String keyword,
            String topic,
            BigDecimal minFee,
            BigDecimal maxFee,
            Boolean active) {

        return repository.searchWorkshops(
                normalize(keyword),
                normalize(topic),
                minFee,
                maxFee,
                active);
    }

    @Override
    public Page<Workshop> searchPage(
            String keyword,
            int page,
            String sortBy,
            String direction) {

        String field = "fee".equals(sortBy)
                ? "fee"
                : "eventDate";

        Sort.Direction order = "desc".equalsIgnoreCase(direction)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        Sort sort = Sort.by(order, field)
                .and(Sort.by("id"));

        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                4,
                sort);

        return repository.searchByTitle(
                keyword == null ? "" : keyword.trim(),
                pageable);
    }

    @Override
    public List<String> findAllTopics() {
        return repository.findAllTopics();
    }

    @Override
    public List<Workshop> findActiveWorkshops() {
        return repository.findActiveWorkshops();
    }

    private String normalize(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }
}