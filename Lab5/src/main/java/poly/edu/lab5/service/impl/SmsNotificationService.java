package poly.edu.lab5.service.impl;

import org.springframework.stereotype.Service;
import poly.edu.lab5.service.NotificationService;

@Service("smsNoti")
public class SmsNotificationService
        implements NotificationService {

    @Override
    public String sendNotification(
            String recipient,
            String workshopTitle) {

        return "[SMS] Tin nhắn đã gửi tới SĐT/MSSV "
                + recipient
                + ": Bạn đã đăng ký thành công WS "
                + workshopTitle;
    }
}