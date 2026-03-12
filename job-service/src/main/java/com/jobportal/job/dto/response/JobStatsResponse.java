package com.jobportal.job.dto.response;

public record JobStatsResponse(
    long totalJobs,
    long activeJobs,
    long closedJobs,
    long totalApplications
) {}
