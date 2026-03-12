package com.jobportal.job.dto.request;

import com.jobportal.job.entity.JobType;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

public record CreateJobRequest(
    @NotBlank(message = "Job title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    String title,

    @NotBlank(message = "Job description is required")
    String description,

    @NotBlank(message = "Company name is required")
    String companyName,

    String location,

    @NotNull(message = "Job type is required")
    JobType jobType,

    @Min(value = 0, message = "Experience min must be >= 0")
    int experienceMin,

    @Min(value = 0, message = "Experience max must be >= 0")
    int experienceMax,

    @Min(value = 0, message = "Salary min must be >= 0")
    Long salaryMin,

    @Min(value = 0, message = "Salary max must be >= 0")
    Long salaryMax,

    List<String> requiredSkills,

    @Future(message = "Application deadline must be a future date")
    LocalDate applicationDeadline
) {}
