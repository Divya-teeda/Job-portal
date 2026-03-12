package com.jobportal.application.dto.response;

import com.jobportal.application.entity.ApplicationStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ApplicationResponse(
        UUID id,
        UUID jobId,
        UUID jobSeekerId,
        ApplicationStatus status,
        String coverLetter,
        String recruiterNotes,
        LocalDateTime appliedAt,
        LocalDateTime updatedAt,
        List<ApplicationStatusHistoryResponse> statusHistory
) {}
