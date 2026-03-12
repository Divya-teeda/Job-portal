package com.jobportal.user.dto.request;

import com.jobportal.user.entity.Role;
import jakarta.validation.constraints.*;

public record RegisterRequest(
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    String name,

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    String email,

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    String password,

    String phone,

    @NotNull(message = "Role is required")
    Role role,

    // Required only for RECRUITER role
    String companyName
) {}
