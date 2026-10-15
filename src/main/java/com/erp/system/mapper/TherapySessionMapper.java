package com.erp.system.mapper;

import com.erp.system.payload.response.TherapySessionResponse;
import com.erp.system.persistence.entity.TherapySessionEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TherapySessionMapper {

    @Mapping(target = "patientName", ignore = true)
    @Mapping(target = "therapyName", ignore = true)
    TherapySessionResponse toResponse(TherapySessionEntity entity);
}
