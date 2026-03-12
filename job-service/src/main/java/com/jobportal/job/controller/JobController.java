package com.jobportal.job.controller;

import com.jobportal.job.dto.request.CreateJobRequest;
import com.jobportal.job.dto.response.JobResponse;
import com.jobportal.job.dto.response.JobStatsResponse;
import com.jobportal.job.entity.JobType;
import com.jobportal.job.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Jobs", description = "Job listing management")
public class JobController {

    private final JobService jobService;

    @GetMapping
    @Operation(summary = "Search/list all active jobs — public")
    public ResponseEntity<Page<JobResponse>> searchJobs(
            @RequestParam(required = false) String location,
            @RequestParam(required = false) JobType jobType,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer experienceMin,
            @RequestParam(required = false) Integer experienceMax,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ResponseEntity.ok(
                jobService.searchJobs(location, jobType, search, experienceMin, experienceMax, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get job by ID — public")
    public ResponseEntity<JobResponse> getJob(@PathVariable UUID id) {
        return ResponseEntity.ok(jobService.getJobById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('RECRUITER')")
    @SecurityRequirement(name = "Bearer Auth")
    @Operation(summary = "Create a new job — RECRUITER only")
    public ResponseEntity<JobResponse> createJob(
            @Valid @RequestBody CreateJobRequest request,
            @RequestHeader("X-User-Id") UUID recruiterId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.createJob(request, recruiterId));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('RECRUITER')")
    @SecurityRequirement(name = "Bearer Auth")
    @Operation(summary = "Update own job — RECRUITER only")
    public ResponseEntity<JobResponse> updateJob(
            @PathVariable UUID id,
            @Valid @RequestBody CreateJobRequest request,
            @RequestHeader("X-User-Id") UUID recruiterId) {
        return ResponseEntity.ok(jobService.updateJob(id, request, recruiterId));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Auth")
    @Operation(summary = "Soft-delete (close) a job — RECRUITER (own) or ADMIN")
    public ResponseEntity<Void> deleteJob(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID userId,
            @RequestHeader("X-User-Role") String userRole) {
        jobService.deleteJob(id, userId, userRole);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/my-jobs")
    @PreAuthorize("hasRole('RECRUITER')")
    @SecurityRequirement(name = "Bearer Auth")
    @Operation(summary = "Get my posted jobs — RECRUITER only")
    public ResponseEntity<Page<JobResponse>> getMyJobs(
            @RequestHeader("X-User-Id") UUID recruiterId,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ResponseEntity.ok(jobService.getMyJobs(recruiterId, pageable));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('RECRUITER')")
    @SecurityRequirement(name = "Bearer Auth")
    @Operation(summary = "Get job stats — RECRUITER only")
    public ResponseEntity<JobStatsResponse> getStats(@RequestHeader("X-User-Id") UUID recruiterId) {
        return ResponseEntity.ok(jobService.getStats(recruiterId));
    }
}
