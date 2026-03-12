package com.jobportal.job.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

@FeignClient(name = "application-service")
public interface ApplicationServiceClient {

    @GetMapping("/api/applications/count-by-recruiter")
    long countApplicationsByRecruiter(@RequestParam("recruiterId") UUID recruiterId);
}
