package com.jobportal.user.dto.response;

import com.jobportal.user.entity.Role;
import java.util.UUID;

public record AuthResponse(
    String accessToken,
    String refreshToken,
    UUID userId,
    Role role
) {}
