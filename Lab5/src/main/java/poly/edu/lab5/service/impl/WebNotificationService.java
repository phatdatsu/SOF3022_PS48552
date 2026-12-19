package poly.edu.lab5.service.impl;

import org.springframework.stereotype.Service;
import poly.edu.lab5.service.NotificationService;

@Service("webNoti")
public class WebNotificationService
        implements NotificationService {

    @Override
    public String sendNotification(
            String recipient,
            String workshopTitle) {

        return "[WEB NOTIFICATION] Thông báo trên website cho "
                + recipient
                + ": Đăng ký '"
                + workshopTitle
                + "' thành công!";
    }
}