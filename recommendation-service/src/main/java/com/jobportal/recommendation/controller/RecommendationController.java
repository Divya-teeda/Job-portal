package com.jobportal.recommendation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/recommendations")
@Slf4j
@Tag(name = "Recommendations", description = "Job recommendations for seekers")
public class RecommendationController {

    @GetMapping
    @Operation(summary = "Get recommended jobs for the current seeker — SEEKER only")
    public ResponseEntity<List<Map<String, Object>>> getRecommendations(
            @RequestHeader("X-User-Id") UUID jobSeekerId) {
        log.info("Recommendations requested for seeker: {} — not yet implemented", jobSeekerId);
        return ResponseEntity.ok(List.of(
                Map.of("message", "Recommendations feature coming soon")
        ));
    }
}
