package com.jobportal.application.service;

import com.jobportal.application.client.JobServiceClient;
import com.jobportal.application.config.KafkaConfig;
import com.jobportal.application.dto.event.ApplicationEvent;
import com.jobportal.application.dto.request.ApplyJobRequest;
import com.jobportal.application.dto.request.UpdateStatusRequest;
import com.jobportal.application.dto.response.ApplicationResponse;
import com.jobportal.application.dto.response.JobSummaryResponse;
import com.jobportal.application.entity.Application;
import com.jobportal.application.entity.ApplicationStatus;
import com.jobportal.application.entity.ApplicationStatusHistory;
import com.jobportal.application.exception.DuplicateApplicationException;
import com.jobportal.application.exception.EntityNotFoundException;
import com.jobportal.application.exception.InvalidStatusTransitionException;
import com.jobportal.application.mapper.ApplicationMapper;
import com.jobportal.application.repository.ApplicationRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final ApplicationMapper applicationMapper;
    private final JobServiceClient jobServiceClient;
    private final KafkaTemplate<String, ApplicationEvent> kafkaTemplate;

    @Transactional
    public ApplicationResponse apply(ApplyJobRequest request, UUID jobSeekerId) {
        if (applicationRepository.existsByJobIdAndJobSeekerId(request.jobId(), jobSeekerId)) {
            throw new DuplicateApplicationException(
                    "You have already applied for job: " + request.jobId());
        }

        JobSummaryResponse job;
        try {
            job = jobServiceClient.getJob(request.jobId());
        } catch (FeignException.NotFound e) {
            throw new EntityNotFoundException("Job not found with id: " + request.jobId());
        } catch (FeignException e) {
            log.error("Failed to fetch job {} from job-service: {}", request.jobId(), e.getMessage());
            throw new RuntimeException("Unable to verify job details. Please try again.");
        }
        if (!"ACTIVE".equals(job.status())) {
            throw new InvalidStatusTransitionException("Job is not accepting applications");
        }

        Application application = Application.builder()
                .jobId(request.jobId())
                .jobSeekerId(jobSeekerId)
                .recruiterId(job.recruiterId())
                .coverLetter(request.coverLetter())
                .status(ApplicationStatus.APPLIED)
                .build();

        application = applicationRepository.save(application);
        applicationRepository.flush();
        application = findById(application.getId());
        log.info("Application created: {} for job: {} by seeker: {}",
                application.getId(), request.jobId(), jobSeekerId);

        publishEvent(KafkaConfig.TOPIC_APPLICATION_CREATED,
                "APPLICATION_CREATED", application, null, ApplicationStatus.APPLIED);

        return applicationMapper.toResponse(application);
    }

    public Page<ApplicationResponse> getMyApplications(UUID jobSeekerId, Pageable pageable) {
        return applicationRepository.findByJobSeekerId(jobSeekerId, pageable)
                .map(applicationMapper::toResponse);
    }

    public ApplicationResponse getApplicationById(UUID id, UUID requesterId, String role) {
        Application application = findWithHistory(id);
        if ("JOB_SEEKER".equals(role) && !application.getJobSeekerId().equals(requesterId)) {
            throw new AccessDeniedException("You can only view your own applications");
        }
        if ("RECRUITER".equals(role) && !application.getRecruiterId().equals(requesterId)) {
            throw new AccessDeniedException("You can only view applications for your jobs");
        }
        return applicationMapper.toResponse(application);
    }

    public Page<ApplicationResponse> getApplicationsByJob(UUID jobId, UUID recruiterId, Pageable pageable) {
        // Verify recruiter owns this job by fetching from job-service
        try {
            JobSummaryResponse job = jobServiceClient.getJob(jobId);
            if (!job.recruiterId().equals(recruiterId)) {
                throw new AccessDeniedException("You can only view applications for your own jobs");
            }
        } catch (AccessDeniedException e) {
            throw e;
        } catch (FeignException.NotFound e) {
            throw new EntityNotFoundException("Job not found with id: " + jobId);
        } catch (FeignException e) {
            log.warn("Could not verify job ownership from job-service, falling back to local check: {}", e.getMessage());
            // Fallback: verify via cached recruiterId in existing applications
            applicationRepository.findByJobId(jobId, Pageable.ofSize(1)).getContent().stream()
                    .findFirst()
                    .ifPresent(app -> {
                        if (!app.getRecruiterId().equals(recruiterId)) {
                            throw new AccessDeniedException("You can only view applications for your own jobs");
                        }
                    });
        }
        return applicationRepository.findByJobId(jobId, pageable)
                .map(applicationMapper::toResponse);
    }

    @Transactional
    public ApplicationResponse updateStatus(UUID id, UpdateStatusRequest request,
                                             UUID recruiterId) {
        Application application = findWithHistory(id);

        if (!application.getRecruiterId().equals(recruiterId)) {
            throw new AccessDeniedException("You can only update applications for your jobs");
        }

        ApplicationStatus currentStatus = application.getStatus();
        if (!currentStatus.canTransitionTo(request.status())) {
            throw new InvalidStatusTransitionException(
                    "Cannot transition from " + currentStatus + " to " + request.status() +
                    ". Valid transitions: " + currentStatus.validNextStatuses());
        }

        ApplicationStatusHistory history = ApplicationStatusHistory.builder()
                .application(application)
                .oldStatus(currentStatus)
                .newStatus(request.status())
                .changedBy(recruiterId)
                .remarks(request.remarks())
                .build();

        application.getStatusHistory().add(history);
        application.setStatus(request.status());
        application = applicationRepository.save(application);

        log.info("Application {} status updated: {} → {} by recruiter: {}",
                id, currentStatus, request.status(), recruiterId);

        publishEvent(KafkaConfig.TOPIC_APPLICATION_STATUS_UPDATED,
                "APPLICATION_STATUS_UPDATED", application, currentStatus, request.status());

        return applicationMapper.toResponse(application);
    }

    @Transactional
    public void withdraw(UUID id, UUID jobSeekerId) {
        Application application = findById(id);

        if (!application.getJobSeekerId().equals(jobSeekerId)) {
            throw new AccessDeniedException("You can only withdraw your own applications");
        }
        if (application.getStatus() != ApplicationStatus.APPLIED) {
            throw new InvalidStatusTransitionException(
                    "Can only withdraw applications in APPLIED status. Current: " + application.getStatus());
        }

        applicationRepository.delete(application);
        log.info("Application {} withdrawn by seeker: {}", id, jobSeekerId);
    }

    public long countApplicationsByRecruiter(UUID recruiterId) {
        return applicationRepository.countByRecruiterId(recruiterId);
    }

    private Application findById(UUID id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Application not found with id: " + id));
    }

    private Application findWithHistory(UUID id) {
        return applicationRepository.findByIdWithHistory(id)
                .orElseThrow(() -> new EntityNotFoundException("Application not found with id: " + id));
    }

    private void publishEvent(String topic, String eventType, Application application,
                               ApplicationStatus oldStatus, ApplicationStatus newStatus) {
        try {
            ApplicationEvent event = new ApplicationEvent(
                    eventType,
                    application.getId(),
                    application.getJobId(),
                    application.getJobSeekerId(),
                    oldStatus,
                    newStatus,
                    LocalDateTime.now()
            );
            kafkaTemplate.send(topic, application.getId().toString(), event);
            log.info("Published event: {} for application: {}", eventType, application.getId());
        } catch (Exception e) {
            log.warn("Failed to publish Kafka event {}: {}", eventType, e.getMessage());
        }
    }
}
