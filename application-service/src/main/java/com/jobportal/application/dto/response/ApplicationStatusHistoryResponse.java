package com.jobportal.application.dto.response;

import com.jobportal.application.entity.ApplicationStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record ApplicationStatusHistoryResponse(
        UUID id,
        ApplicationStatus oldStatus,
        ApplicationStatus newStatus,
        UUID changedBy,
        LocalDateTime changedAt,
        String remarks
) {}
