package poly.edu.lab8.service.impl;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import poly.edu.lab8.entity.Registration;
import poly.edu.lab8.service.MailService;

@Service("lab8MailService")
public class MailServiceImpl implements MailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String from;

    private record MailJob(
            SimpleMailMessage message,
            int attempts) {
    }

    private final Queue<MailJob> mailQueue = new ConcurrentLinkedQueue<>();

    public MailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    private SimpleMailMessage createMessage(
            String to, String subject, String body) {

        if (from == null || from.isBlank()) {
            throw new IllegalStateException(
                    "Chua cau hinh MAIL_USERNAME");
        }

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);

        return message;
    }

    // Bai 2: Gui email truc tiep
    @Override
    public void send(String to, String subject, String body) {

        SimpleMailMessage message = createMessage(to, subject, body);

        mailSender.send(message);

        System.out.println("[LAB8 MAIL] Gui thanh cong");
    }

    // Bai 3: Dua email vao queue
    @Override
    public void queue(String to, String subject, String body) {

        SimpleMailMessage message = createMessage(to, subject, body);

        mailQueue.offer(new MailJob(message, 0));

        System.out.println(
                "[LAB8 MAIL] Queue size: " + mailQueue.size());
    }

    // Tao noi dung email xac nhan
    private String registrationBody(Registration r) {

        String paid = Boolean.TRUE.equals(r.getPaid())
                ? "Đã thanh toán"
                : "Chưa thanh toán";

        return """
                Xin chào %s,

                Bạn đã đăng ký Workshop thành công.

                Tên Workshop: %s
                Ngày tổ chức: %s
                Trạng thái thanh toán: %s

                Cảm ơn bạn đã đăng ký!

                FPT Polytechnic
                """.formatted(
                r.getStudentName(),
                r.getWorkshop().getTitle(),
                r.getWorkshop().getEventDate(),
                paid);
    }

    @Override
    public void sendRegistration(Registration r) {

        send(
                r.getEmail(),
                "Xác nhận đăng ký Workshop",
                registrationBody(r));
    }

    @Override
    public void queueRegistration(Registration r) {

        queue(
                r.getEmail(),
                "Xác nhận đăng ký Workshop",
                registrationBody(r));
    }

    // Lay email trong queue moi 5 giay
    @Scheduled(fixedDelay = 5000)
    public void processQueue() {

        MailJob job = mailQueue.poll();

        if (job == null) {
            return;
        }

        try {

            mailSender.send(job.message());

            System.out.println(
                    "[LAB8 MAIL] Gui email nen thanh cong");

        } catch (Exception e) {

            System.err.println(
                    "[LAB8 MAIL] Gui that bai: "
                            + e.getClass().getSimpleName());

            // Thu lai toi da 3 lan gui
            if (job.attempts() < 2) {

                mailQueue.offer(
                        new MailJob(
                                job.message(),
                                job.attempts() + 1));

            } else {

                System.err.println(
                        "[LAB8 MAIL] Da het so lan thu lai");
            }
        }
    }

    @Override
    public int getQueueSize() {
        return mailQueue.size();
    }
}