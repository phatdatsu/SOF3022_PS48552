package poly.edu.lab8.task;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component("lab8SystemTask")
public class SystemTask {

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @Scheduled(fixedDelay = 5000)
    public void checkSystem() {

        System.out.println(
                "[LAB8 - FixedDelay] Kiem tra he thong: "
                        + LocalDateTime.now().format(formatter));
    }

    @Scheduled(cron = "0 * * * * *")
    public void checkEveryMinute() {

        System.out.println(
                "[LAB8 - Cron] He thong dang hoat dong: "
                        + LocalDateTime.now().format(formatter));
    }
}