package com.erp.system.mapper;

import com.erp.system.payload.request.CreateTherapyAssignmentRequest;
import com.erp.system.payload.response.TherapyAssignmentResponse;
import com.erp.system.persistence.entity.TherapyAssignmentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TherapyAssignmentMapper {

    @Mapping(target = "patientName", ignore = true)
    @Mapping(target = "therapyName", ignore = true)
    @Mapping(target = "packageName", ignore = true)
    @Mapping(target = "medicineName", ignore = true)
    TherapyAssignmentResponse toResponse(TherapyAssignmentEntity entity);

    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "isDelete", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "modifiedBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "modifiedAt", ignore = true)
    TherapyAssignmentEntity toEntity(CreateTherapyAssignmentRequest request);
}
