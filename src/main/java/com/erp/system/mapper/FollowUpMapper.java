package com.erp.system.mapper;

import com.erp.system.payload.response.FollowUpResponse;
import com.erp.system.persistence.entity.FollowUpEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FollowUpMapper {

    FollowUpResponse toResponse(FollowUpEntity followUp);
}
