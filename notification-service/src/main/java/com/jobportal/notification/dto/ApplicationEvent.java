package com.jobportal.notification.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record ApplicationEvent(
        String eventType,
        UUID applicationId,
        UUID jobId,
        UUID jobSeekerId,
        String oldStatus,
        String newStatus,
        LocalDateTime occurredAt
) {
    public ApplicationEvent() {
        this(null, null, null, null, null, null, null);
    }
}
