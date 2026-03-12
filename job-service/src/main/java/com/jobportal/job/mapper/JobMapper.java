package com.jobportal.job.mapper;

import com.jobportal.job.dto.request.CreateJobRequest;
import com.jobportal.job.dto.response.JobResponse;
import com.jobportal.job.entity.Job;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface JobMapper {
    JobResponse toResponse(Job job);
    Job toEntity(CreateJobRequest request);
    void updateEntityFromRequest(CreateJobRequest request, @MappingTarget Job job);
}
