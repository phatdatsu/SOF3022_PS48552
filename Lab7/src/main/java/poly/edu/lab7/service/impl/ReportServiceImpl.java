package poly.edu.lab7.service.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;

import poly.edu.lab7.projection.WorkshopReport;
import poly.edu.lab7.repository.RegistrationRepository;
import poly.edu.lab7.repository.WorkshopRepository;
import poly.edu.lab7.service.ReportService;

@Service("lab7ReportService")
public class ReportServiceImpl implements ReportService {

    private final RegistrationRepository registrationRepository;
    private final WorkshopRepository workshopRepository;

    public ReportServiceImpl(
            RegistrationRepository registrationRepository,
            WorkshopRepository workshopRepository) {

        this.registrationRepository = registrationRepository;
        this.workshopRepository = workshopRepository;
    }

    @Override
    public List<WorkshopReport> getWorkshopReport() {
        return registrationRepository.getWorkshopReport();
    }

    @Override
    public List<Object[]> getTopWorkshopNative() {
        return workshopRepository.getTopWorkshopNative();
    }

    @Override
    public BigDecimal getTotalRevenue() {
        return getWorkshopReport()
                .stream()
                .map(WorkshopReport::getRevenue)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}