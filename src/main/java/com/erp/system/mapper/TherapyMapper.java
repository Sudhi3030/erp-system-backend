package com.erp.system.mapper;

import com.erp.system.payload.request.CreateTherapyRequest;
import com.erp.system.payload.request.UpdateTherapyRequest;
import com.erp.system.payload.response.TherapyResponse;
import com.erp.system.persistence.entity.TherapyEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TherapyMapper {

    TherapyResponse toResponse(TherapyEntity therapy);

    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "isDelete", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "modifiedBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "modifiedAt", ignore = true)
    TherapyEntity toEntity(CreateTherapyRequest request);

    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "isDelete", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "modifiedBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "modifiedAt", ignore = true)
    void updateEntityFromRequest(UpdateTherapyRequest request, @MappingTarget TherapyEntity therapy);
}
