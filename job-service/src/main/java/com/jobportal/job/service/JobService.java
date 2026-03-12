package com.jobportal.job.service;

import com.jobportal.job.client.ApplicationServiceClient;
import com.jobportal.job.dto.request.CreateJobRequest;
import com.jobportal.job.dto.response.JobResponse;
import com.jobportal.job.dto.response.JobStatsResponse;
import com.jobportal.job.entity.Job;
import com.jobportal.job.entity.JobStatus;
import com.jobportal.job.entity.JobType;
import com.jobportal.job.exception.EntityNotFoundException;
import com.jobportal.job.mapper.JobMapper;
import com.jobportal.job.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobService {

    private final JobRepository jobRepository;
    private final JobMapper jobMapper;
    private final ApplicationServiceClient applicationServiceClient;

    @Cacheable(value = "job", key = "#id")
    public JobResponse getJobById(UUID id) {
        log.info("[Cache MISS] Fetching job from DB: {}", id);
        Job job = findJobById(id);
        return jobMapper.toResponse(job);
    }

    public Page<JobResponse> searchJobs(String location, JobType jobType, String search,
                                         Integer experienceMin, Integer experienceMax,
                                         Pageable pageable) {
        // Strip sort from pageable — native SQL queries have their own ORDER BY
        Pageable unsorted = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
        Page<Job> jobs;
        if (search != null && !search.isBlank()) {
            log.info("[Cache MISS] Full-text search: '{}'", search);
            jobs = jobRepository.fullTextSearch(
                    location,
                    jobType != null ? jobType.name() : null,
                    experienceMin, experienceMax, search, unsorted);
        } else {
            jobs = jobRepository.searchJobs(location, jobType != null ? jobType.name() : null,
                    experienceMin, experienceMax, unsorted);
        }
        return jobs.map(jobMapper::toResponse);
    }

    @Transactional
    @CacheEvict(value = "job", allEntries = true)
    public JobResponse createJob(CreateJobRequest request, UUID recruiterId) {
        Job job = jobMapper.toEntity(request);
        job.setRecruiterId(recruiterId);
        job.setStatus(JobStatus.ACTIVE);
        job = jobRepository.save(job);

        // Update full-text search vector after save
        updateSearchVector(job.getId());

        log.info("Job created: {} by recruiter: {}", job.getId(), recruiterId);
        return jobMapper.toResponse(jobRepository.findById(job.getId()).orElseThrow());
    }

    @Transactional
    @CacheEvict(value = "job", key = "#id")
    public JobResponse updateJob(UUID id, CreateJobRequest request, UUID recruiterId) {
        Job job = findJobById(id);
        if (!job.getRecruiterId().equals(recruiterId)) {
            throw new AccessDeniedException("You can only update your own job postings");
        }
        jobMapper.updateEntityFromRequest(request, job);
        job = jobRepository.save(job);
        updateSearchVector(job.getId());
        log.info("Job updated: {}", id);
        return jobMapper.toResponse(job);
    }

    @Transactional
    @CacheEvict(value = "job", key = "#id")
    public void deleteJob(UUID id, UUID userId, String userRole) {
        Job job = findJobById(id);
        boolean isAdmin = "ADMIN".equals(userRole);
        boolean isOwner = job.getRecruiterId().equals(userId);

        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("You can only delete your own job postings");
        }

        job.setStatus(JobStatus.CLOSED);
        jobRepository.save(job);
        log.info("Job soft-deleted (status=CLOSED): {} by user: {}", id, userId);
    }

    public Page<JobResponse> getMyJobs(UUID recruiterId, Pageable pageable) {
        return jobRepository.findByRecruiterId(recruiterId, pageable).map(jobMapper::toResponse);
    }

    public JobStatsResponse getStats(UUID recruiterId) {
        long total = jobRepository.countByRecruiterId(recruiterId);
        long active = jobRepository.countByRecruiterIdAndStatus(recruiterId, JobStatus.ACTIVE);
        long closed = jobRepository.countByRecruiterIdAndStatus(recruiterId, JobStatus.CLOSED);

        long applications = 0;
        try {
            applications = applicationServiceClient.countApplicationsByRecruiter(recruiterId);
        } catch (Exception e) {
            log.warn("Could not fetch application count from application-service: {}", e.getMessage());
        }

        return new JobStatsResponse(total, active, closed, applications);
    }

    private Job findJobById(UUID id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Job not found with id: " + id));
    }

    /**
     * Updates the tsvector search_vector column via native SQL.
     * Called after insert/update to keep full-text index current.
     */
    @Transactional
    public void updateSearchVector(UUID jobId) {
        jobRepository.flush();
        // The tsvector is automatically updated by the DB trigger (defined in schema migration)
        // as an alternative, we could call a native query here:
        // entityManager.createNativeQuery("UPDATE jobs SET search_vector = to_tsvector('english', title || ' ' || COALESCE(description,'')) WHERE id = :id")
        //   .setParameter("id", jobId).executeUpdate();
    }
}
