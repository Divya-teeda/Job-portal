package com.jobportal.application.controller;

import com.jobportal.application.dto.request.ApplyJobRequest;
import com.jobportal.application.dto.request.UpdateStatusRequest;
import com.jobportal.application.dto.response.ApplicationResponse;
import com.jobportal.application.service.ApplicationService;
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
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Applications", description = "Job application management")
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping
    @PreAuthorize("hasRole('JOB_SEEKER')")
    @SecurityRequirement(name = "Bearer Auth")
    @Operation(summary = "Apply to a job — SEEKER only")
    public ResponseEntity<ApplicationResponse> apply(
            @Valid @RequestBody ApplyJobRequest request,
            @RequestHeader("X-User-Id") UUID jobSeekerId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.apply(request, jobSeekerId));
    }

    @GetMapping("/my-applications")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    @SecurityRequirement(name = "Bearer Auth")
    @Operation(summary = "Get my applications — SEEKER only")
    public ResponseEntity<Page<ApplicationResponse>> getMyApplications(
            @RequestHeader("X-User-Id") UUID jobSeekerId,
            @PageableDefault(size = 10, sort = "appliedAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ResponseEntity.ok(applicationService.getMyApplications(jobSeekerId, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('JOB_SEEKER') or hasRole('RECRUITER')")
    @SecurityRequirement(name = "Bearer Auth")
    @Operation(summary = "Get application by ID — SEEKER (own) or RECRUITER (own job)")
    public ResponseEntity<ApplicationResponse> getApplication(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID requesterId,
            @RequestHeader("X-User-Role") String role) {
        return ResponseEntity.ok(applicationService.getApplicationById(id, requesterId, role));
    }

    @GetMapping("/job/{jobId}")
    @PreAuthorize("hasRole('RECRUITER')")
    @SecurityRequirement(name = "Bearer Auth")
    @Operation(summary = "Get all applications for a job — RECRUITER only (own jobs)")
    public ResponseEntity<Page<ApplicationResponse>> getApplicationsByJob(
            @PathVariable UUID jobId,
            @RequestHeader("X-User-Id") UUID recruiterId,
            @PageableDefault(size = 10, sort = "appliedAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ResponseEntity.ok(applicationService.getApplicationsByJob(jobId, recruiterId, pageable));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('RECRUITER')")
    @SecurityRequirement(name = "Bearer Auth")
    @Operation(summary = "Update application status — RECRUITER only (state machine enforced)")
    public ResponseEntity<ApplicationResponse> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateStatusRequest request,
            @RequestHeader("X-User-Id") UUID recruiterId) {
        return ResponseEntity.ok(applicationService.updateStatus(id, request, recruiterId));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    @SecurityRequirement(name = "Bearer Auth")
    @Operation(summary = "Withdraw application — SEEKER only (only when status=APPLIED)")
    public ResponseEntity<Void> withdraw(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID jobSeekerId) {
        applicationService.withdraw(id, jobSeekerId);
        return ResponseEntity.noContent().build();
    }

    // Internal endpoint called by job-service to get application count for stats
    @GetMapping("/count-by-recruiter")
    @Operation(summary = "Count applications by recruiter — internal use")
    public ResponseEntity<Long> countByRecruiter(@RequestParam UUID recruiterId) {
        return ResponseEntity.ok(applicationService.countApplicationsByRecruiter(recruiterId));
    }
}
