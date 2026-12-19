package poly.edu.lab7.service;

import java.math.BigDecimal;
import java.util.List;

import poly.edu.lab7.projection.WorkshopReport;

public interface ReportService {

    List<WorkshopReport> getWorkshopReport();

    List<Object[]> getTopWorkshopNative();

    BigDecimal getTotalRevenue();
}