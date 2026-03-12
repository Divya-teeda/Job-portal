package com.jobportal.user.mapper;

import com.jobportal.user.dto.response.UserResponse;
import com.jobportal.user.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponse toResponse(User user);
}
