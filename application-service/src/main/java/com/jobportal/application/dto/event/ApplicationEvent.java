package com.jobportal.application.dto.event;

import com.jobportal.application.entity.ApplicationStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record ApplicationEvent(
        String eventType,       // "APPLICATION_CREATED" or "APPLICATION_STATUS_UPDATED"
        UUID applicationId,
        UUID jobId,
        UUID jobSeekerId,
        ApplicationStatus oldStatus,
        ApplicationStatus newStatus,
        LocalDateTime occurredAt
) {}
