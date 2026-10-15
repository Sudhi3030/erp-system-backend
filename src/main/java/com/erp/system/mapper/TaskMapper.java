package com.erp.system.mapper;

import com.erp.system.payload.request.CreateTaskRequest;
import com.erp.system.payload.request.UpdateTaskRequest;
import com.erp.system.payload.response.TaskResponse;
import com.erp.system.persistence.entity.TaskEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TaskMapper {

    TaskResponse toResponse(TaskEntity task);

    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "isDelete", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "modifiedBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "modifiedAt", ignore = true)
    TaskEntity toEntity(CreateTaskRequest request);

    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "isDelete", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "modifiedBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "modifiedAt", ignore = true)
    void updateEntityFromRequest(UpdateTaskRequest request, @MappingTarget TaskEntity task);
}
