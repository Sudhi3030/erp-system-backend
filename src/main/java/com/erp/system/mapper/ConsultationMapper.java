package com.erp.system.mapper;

import com.erp.system.payload.request.CreateConsultationRequest;
import com.erp.system.payload.request.UpdateConsultationRequest;
import com.erp.system.payload.response.ConsultationResponse;
import com.erp.system.persistence.entity.ConsultationEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ConsultationMapper {

    @Mapping(target = "patientName", ignore = true)
    ConsultationResponse toResponse(ConsultationEntity consultation);

    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "isDelete", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "modifiedBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "modifiedAt", ignore = true)
    ConsultationEntity toEntity(CreateConsultationRequest request);

    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "isDelete", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "modifiedBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "modifiedAt", ignore = true)
    void updateEntityFromRequest(UpdateConsultationRequest request, @MappingTarget ConsultationEntity consultation);
}
