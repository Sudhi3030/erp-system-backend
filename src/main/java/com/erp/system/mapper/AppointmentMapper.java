package com.erp.system.mapper;

import com.erp.system.payload.request.CreateAppointmentRequest;
import com.erp.system.payload.request.UpdateAppointmentRequest;
import com.erp.system.payload.response.AppointmentResponse;
import com.erp.system.persistence.entity.AppointmentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface AppointmentMapper {

    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "cancelReason", ignore = true)
    @Mapping(target = "deleteReason", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "isDelete", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "modifiedBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "modifiedAt", ignore = true)
    AppointmentEntity toEntity(CreateAppointmentRequest request);

    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "cancelReason", ignore = true)
    @Mapping(target = "deleteReason", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "isDelete", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "modifiedBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "modifiedAt", ignore = true)
    void updateEntityFromRequest(UpdateAppointmentRequest request, @MappingTarget AppointmentEntity appointment);
}
