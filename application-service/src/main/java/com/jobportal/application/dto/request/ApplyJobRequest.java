package com.jobportal.application.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record ApplyJobRequest(
        @NotNull(message = "Job ID is required")
        UUID jobId,

        @Size(max = 5000, message = "Cover letter must not exceed 5000 characters")
        String coverLetter
) {}
