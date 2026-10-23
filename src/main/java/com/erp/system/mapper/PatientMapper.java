package com.erp.system.mapper;

import com.erp.system.payload.request.CreatePatientRequest;
import com.erp.system.payload.request.UpdatePatientRequest;
import com.erp.system.payload.response.PatientResponse;
import com.erp.system.persistence.entity.PatientEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface PatientMapper {

    @Mapping(target = "doctorName", ignore = true)
    @Mapping(target = "assignedDoctorName", ignore = true)
    PatientResponse toResponse(PatientEntity patient);

    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "idNumber", ignore = true)
    @Mapping(target = "registrationDate", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "isDelete", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "modifiedBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "modifiedAt", ignore = true)
    PatientEntity toEntity(CreatePatientRequest request);

    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "idNumber", ignore = true)
    @Mapping(target = "registrationDate", ignore = true)
    @Mapping(target = "isDelete", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "modifiedBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "modifiedAt", ignore = true)
    void updateEntityFromRequest(UpdatePatientRequest request, @MappingTarget PatientEntity patient);
}
