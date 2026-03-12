package com.jobportal.notification.service;

import com.jobportal.notification.entity.NotificationLog;
import com.jobportal.notification.entity.NotificationStatus;
import com.jobportal.notification.repository.NotificationLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final NotificationLogRepository logRepository;

    public void sendEmail(UUID recipientId, String toEmail, String subject,
                          String body, String eventType, UUID applicationId) {
        NotificationStatus status = NotificationStatus.SENT;
        String errorMessage = null;

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(body);
            message.setFrom("noreply@jobportal.com");
            mailSender.send(message);
            log.info("Email sent to {} for event: {}", toEmail, eventType);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", toEmail, e.getMessage());
            status = NotificationStatus.FAILED;
            errorMessage = e.getMessage();
        }

        logRepository.save(NotificationLog.builder()
                .recipientId(recipientId)
                .email(toEmail)
                .subject(subject)
                .body(body)
                .status(status)
                .eventType(eventType)
                .applicationId(applicationId)
                .errorMessage(errorMessage)
                .build());
    }
}
