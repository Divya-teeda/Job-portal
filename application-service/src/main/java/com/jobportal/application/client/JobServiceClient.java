package com.jobportal.application.client;

import com.jobportal.application.dto.response.JobSummaryResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name = "job-service", path = "/api/jobs")
public interface JobServiceClient {

    @GetMapping("/{id}")
    JobSummaryResponse getJob(@PathVariable("id") UUID id);
}
