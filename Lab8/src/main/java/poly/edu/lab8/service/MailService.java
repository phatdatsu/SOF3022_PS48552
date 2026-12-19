package poly.edu.lab8.service;

import poly.edu.lab8.entity.Registration;

public interface MailService {

    void send(String to, String subject, String body);

    void queue(String to, String subject, String body);

    void sendRegistration(Registration registration);

    void queueRegistration(Registration registration);

    int getQueueSize();
}