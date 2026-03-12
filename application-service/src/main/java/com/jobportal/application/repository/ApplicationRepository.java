package com.jobportal.application.repository;

import com.jobportal.application.entity.Application;
import com.jobportal.application.entity.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ApplicationRepository extends JpaRepository<Application, UUID> {

    boolean existsByJobIdAndJobSeekerId(UUID jobId, UUID jobSeekerId);

    Page<Application> findByJobSeekerId(UUID jobSeekerId, Pageable pageable);

    Page<Application> findByJobId(UUID jobId, Pageable pageable);

    long countByRecruiterId(UUID recruiterId);

    long countByJobId(UUID jobId);

    long countByJobIdAndStatus(UUID jobId, ApplicationStatus status);

    @Query("SELECT a FROM Application a LEFT JOIN FETCH a.statusHistory WHERE a.id = :id")
    Optional<Application> findByIdWithHistory(@Param("id") UUID id);
}
