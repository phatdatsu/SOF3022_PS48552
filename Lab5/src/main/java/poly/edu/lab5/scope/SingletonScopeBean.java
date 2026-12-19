package poly.edu.lab5.scope;

import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Component
public class SingletonScopeBean {

    private final String instanceId = UUID.randomUUID().toString().substring(0, 8);

    private final String createdAt = LocalTime.now().format(
            DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));

    public String getInstanceId() {
        return instanceId;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}