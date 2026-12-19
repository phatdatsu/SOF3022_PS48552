
package poly.edu.lab5.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import poly.edu.lab5.service.NotificationService;

@Service("emailNoti")
public class EmailNotificationService implements NotificationService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String from;

    @Override
    public String sendNotification(String recipient, String workshopTitle) {

        try {
            if (from.isBlank()) return "[EMAIL] Chưa cấu hình Gmail SMTP.";
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);

            message.setTo(recipient);
            message.setSubject("Xác nhận đăng ký Workshop");
            message.setText(
                    "Chào bạn!\n\n"
                            + "Bạn đã đăng ký thành công Workshop: "
                            + workshopTitle
                            + "\n\nFPT Polytechnic");

            mailSender.send(message);

            return "[EMAIL] Gửi thành công tới: " + recipient;

        } catch (Exception e) {
            e.printStackTrace();

            return "[EMAIL LỖI] " + e.getMessage();
        }
    }
}
