package com.jobportal.user.dto.request;

import jakarta.validation.constraints.Size;
import java.util.List;

public record UpdateProfileRequest(
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    String name,

    String phone,

    @Size(max = 200, message = "Profile headline must not exceed 200 characters")
    String profileHeadline,

    List<String> skills,

    String resumeUrl,

    String companyName
) {}
