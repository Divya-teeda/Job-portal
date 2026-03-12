package com.jobportal.application.dto.request;

import com.jobportal.application.entity.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateStatusRequest(
        @NotNull(message = "New status is required")
        ApplicationStatus status,

        @Size(max = 1000, message = "Remarks must not exceed 1000 characters")
        String remarks
) {}
