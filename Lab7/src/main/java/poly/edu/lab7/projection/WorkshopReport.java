package poly.edu.lab7.projection;

import java.math.BigDecimal;

public interface WorkshopReport {

    Long getWorkshopId();

    String getTitle();

    String getTopic();

    Long getTotalRegister();

    Long getTotalPaid();

    Long getTotalUnpaid();

    BigDecimal getRevenue();
}