package com.jobportal.notification.consumer;

import com.jobportal.notification.dto.ApplicationEvent;
import com.jobportal.notification.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ApplicationEventConsumer {

    private final EmailService emailService;

    @KafkaListener(topics = "application-created", groupId = "notification-service")
    public void handleApplicationCreated(ApplicationEvent event) {
        log.info("Received APPLICATION_CREATED event for application: {}", event.applicationId());

        // In a real system, we'd fetch the job seeker's email from user-service via Feign.
        // Here we log and send a placeholder notification.
        String subject = "Application Submitted Successfully";
        String body = String.format(
                "Your application (ID: %s) has been submitted successfully for job ID: %s.\n\n" +
                "Status: APPLIED\n\nWe will notify you as your application progresses.",
                event.applicationId(), event.jobId()
        );

        // Placeholder: log only (email lookup requires user-service call)
        log.info("Would send email — Subject: '{}' to seeker: {}", subject, event.jobSeekerId());
    }

    @KafkaListener(topics = "application-status-updated", groupId = "notification-service")
    public void handleApplicationStatusUpdated(ApplicationEvent event) {
        log.info("Received APPLICATION_STATUS_UPDATED event for application: {} — {} → {}",
                event.applicationId(), event.oldStatus(), event.newStatus());

        String subject = "Application Status Update: " + event.newStatus();
        String body = String.format(
                "Your application (ID: %s) status has been updated.\n\n" +
                "Previous Status: %s\nNew Status: %s\n\n" +
                "Log in to the job portal to view details.",
                event.applicationId(), event.oldStatus(), event.newStatus()
        );

        log.info("Would send email — Subject: '{}' to seeker: {}", subject, event.jobSeekerId());
    }
}
