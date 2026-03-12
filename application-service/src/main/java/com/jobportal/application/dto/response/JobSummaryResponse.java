package com.jobportal.application.dto.response;

import java.util.UUID;

public record JobSummaryResponse(
        UUID id,
        String title,
        String companyName,
        UUID recruiterId,
        String status
) {}
