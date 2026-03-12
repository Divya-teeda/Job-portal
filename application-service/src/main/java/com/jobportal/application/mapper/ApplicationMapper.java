package com.jobportal.application.mapper;

import com.jobportal.application.dto.response.ApplicationResponse;
import com.jobportal.application.dto.response.ApplicationStatusHistoryResponse;
import com.jobportal.application.entity.Application;
import com.jobportal.application.entity.ApplicationStatusHistory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ApplicationMapper {

    @Mapping(target = "statusHistory", source = "statusHistory")
    ApplicationResponse toResponse(Application application);

    ApplicationStatusHistoryResponse toHistoryResponse(ApplicationStatusHistory history);
}
