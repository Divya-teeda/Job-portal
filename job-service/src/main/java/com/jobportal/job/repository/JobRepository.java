package com.jobportal.job.repository;

import com.jobportal.job.entity.Job;
import com.jobportal.job.entity.JobStatus;
import com.jobportal.job.entity.JobType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface JobRepository extends JpaRepository<Job, UUID> {

    Page<Job> findByRecruiterId(UUID recruiterId, Pageable pageable);

    long countByRecruiterIdAndStatus(UUID recruiterId, JobStatus status);

    long countByRecruiterId(UUID recruiterId);

    /**
     * Dynamic search with optional filters using native SQL.
     * CAST params to TEXT to avoid PostgreSQL null-type inference issues with bytea.
     */
    @Query(value = """
        SELECT * FROM jobs
        WHERE status = 'ACTIVE'
          AND (CAST(:location AS TEXT) IS NULL OR LOWER(location) LIKE LOWER(CONCAT('%', CAST(:location AS TEXT), '%')))
          AND (CAST(:jobType AS TEXT) IS NULL OR job_type = CAST(:jobType AS TEXT))
          AND (CAST(:experienceMin AS INT) IS NULL OR experience_max >= CAST(:experienceMin AS INT))
          AND (CAST(:experienceMax AS INT) IS NULL OR experience_min <= CAST(:experienceMax AS INT))
        ORDER BY created_at DESC
        """,
        countQuery = """
        SELECT COUNT(*) FROM jobs
        WHERE status = 'ACTIVE'
          AND (CAST(:location AS TEXT) IS NULL OR LOWER(location) LIKE LOWER(CONCAT('%', CAST(:location AS TEXT), '%')))
          AND (CAST(:jobType AS TEXT) IS NULL OR job_type = CAST(:jobType AS TEXT))
          AND (CAST(:experienceMin AS INT) IS NULL OR experience_max >= CAST(:experienceMin AS INT))
          AND (CAST(:experienceMax AS INT) IS NULL OR experience_min <= CAST(:experienceMax AS INT))
        """,
        nativeQuery = true)
    Page<Job> searchJobs(
            @Param("location") String location,
            @Param("jobType") String jobType,
            @Param("experienceMin") Integer experienceMin,
            @Param("experienceMax") Integer experienceMax,
            Pageable pageable);

    /**
     * Full-text search using PostgreSQL tsvector.
     */
    @Query(value = """
        SELECT * FROM jobs
        WHERE status = 'ACTIVE'
          AND (:location IS NULL OR LOWER(location) LIKE LOWER(CONCAT('%', :location, '%')))
          AND (:jobType IS NULL OR job_type = :jobType)
          AND (:experienceMin IS NULL OR experience_max >= :experienceMin)
          AND (:experienceMax IS NULL OR experience_min <= :experienceMax)
          AND (:search IS NULL OR search_vector @@ plainto_tsquery('english', :search))
        ORDER BY
          CASE WHEN :search IS NOT NULL THEN ts_rank(search_vector, plainto_tsquery('english', :search)) END DESC NULLS LAST,
          created_at DESC
        """,
        countQuery = """
        SELECT COUNT(*) FROM jobs
        WHERE status = 'ACTIVE'
          AND (:location IS NULL OR LOWER(location) LIKE LOWER(CONCAT('%', :location, '%')))
          AND (:jobType IS NULL OR job_type = :jobType)
          AND (:experienceMin IS NULL OR experience_max >= :experienceMin)
          AND (:experienceMax IS NULL OR experience_min <= :experienceMax)
          AND (:search IS NULL OR search_vector @@ plainto_tsquery('english', :search))
        """,
        nativeQuery = true)
    Page<Job> fullTextSearch(
            @Param("location") String location,
            @Param("jobType") String jobType,
            @Param("experienceMin") Integer experienceMin,
            @Param("experienceMax") Integer experienceMax,
            @Param("search") String search,
            Pageable pageable);
}
