package com.erp.system.mapper;

import com.erp.system.payload.request.CreatePayrollRequest;
import com.erp.system.payload.response.PayrollResponse;
import com.erp.system.persistence.entity.PayrollEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PayrollMapper {

    PayrollEntity toEntity(CreatePayrollRequest request);

    PayrollResponse toResponse(PayrollEntity entity);
}
