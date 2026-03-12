package com.jobportal.job.dto.response;

import com.jobportal.job.entity.JobStatus;
import com.jobportal.job.entity.JobType;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record JobResponse(
    UUID id,
    String title,
    String description,
    String companyName,
    String location,
    JobType jobType,
    int experienceMin,
    int experienceMax,
    Long salaryMin,
    Long salaryMax,
    List<String> requiredSkills,
    JobStatus status,
    UUID recruiterId,
    LocalDate applicationDeadline,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
