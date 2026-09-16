package com.erp.system.mapper;

import com.erp.system.payload.request.CreateDailyReportRequest;
import com.erp.system.payload.response.DailyReportResponse;
import com.erp.system.persistence.entity.DailyReportEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DailyReportMapper {

    DailyReportEntity toEntity(CreateDailyReportRequest request);

    DailyReportResponse toResponse(DailyReportEntity entity);
}
