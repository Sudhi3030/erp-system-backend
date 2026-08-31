package com.erp.system.mapper;

import com.erp.system.payload.request.CreatePackageRequest;
import com.erp.system.payload.request.UpdatePackageRequest;
import com.erp.system.payload.response.PackageResponse;
import com.erp.system.persistence.entity.PackageEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface PackageMapper {

    @Mapping(target = "therapies", ignore = true)
    PackageResponse toResponse(PackageEntity pkg);

    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "isDelete", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "modifiedBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "modifiedAt", ignore = true)
    PackageEntity toEntity(CreatePackageRequest request);

    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "isDelete", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "modifiedBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "modifiedAt", ignore = true)
    void updateEntityFromRequest(UpdatePackageRequest request, @MappingTarget PackageEntity pkg);
}
