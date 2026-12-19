
package poly.edu.lab5.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WorkshopConfig {

    @Bean(name = "currentSemester")
    public String currentSemester() {
        return "Fall 2026";
    }

    @Bean(name = "maxRegistrationsPerWorkshop")
    public Integer maxRegistrationsPerWorkshop() {
        return 3;
    }

    @Bean(name = "defaultSuccessMessage")
    public String defaultSuccessMessage() {
        return "Chúc mừng bạn đã giữ chỗ thành công tại Workshop!";
    }

    @Bean(name = "organizerName")
    public String organizerName() {
        return "Bộ môn Công nghệ Thông tin - FPT Polytechnic";
    }
}
