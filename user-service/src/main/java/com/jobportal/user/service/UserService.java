package com.jobportal.user.service;

import com.jobportal.user.dto.request.UpdateProfileRequest;
import com.jobportal.user.dto.response.UserResponse;
import com.jobportal.user.entity.Role;
import com.jobportal.user.entity.User;
import com.jobportal.user.exception.EntityNotFoundException;
import com.jobportal.user.mapper.UserMapper;
import com.jobportal.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserResponse getProfile(UUID userId) {
        User user = findUserById(userId);
        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponse updateProfile(UUID userId, UpdateProfileRequest request) {
        User user = findUserById(userId);

        if (request.name() != null) user.setName(request.name());
        if (request.phone() != null) user.setPhone(request.phone());
        if (request.profileHeadline() != null) user.setProfileHeadline(request.profileHeadline());
        if (request.skills() != null) user.setSkills(request.skills());
        if (request.resumeUrl() != null) user.setResumeUrl(request.resumeUrl());
        if (request.companyName() != null) user.setCompanyName(request.companyName());

        user = userRepository.save(user);
        log.info("Profile updated for user: {}", userId);
        return userMapper.toResponse(user);
    }

    public UserResponse getUserById(UUID userId) {
        return userMapper.toResponse(findUserById(userId));
    }

    public Page<UserResponse> getRecruiters(Pageable pageable) {
        return userRepository.findByRole(Role.RECRUITER, pageable)
                .map(userMapper::toResponse);
    }

    private User findUserById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));
    }
}
