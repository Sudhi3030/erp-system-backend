package com.erp.system.mapper;

import com.erp.system.payload.response.NotificationResponse;
import com.erp.system.persistence.entity.NotificationEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface NotificationMapper {

    NotificationResponse toResponse(NotificationEntity notification);
}
