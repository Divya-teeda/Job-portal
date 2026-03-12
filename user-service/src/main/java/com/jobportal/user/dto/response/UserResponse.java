package com.jobportal.user.dto.response;

import com.jobportal.user.entity.Role;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record UserResponse(
    UUID id,
    String name,
    String email,
    String phone,
    Role role,
    String profileHeadline,
    List<String> skills,
    String resumeUrl,
    String companyName,
    boolean isActive,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
