package com.erp.system.payload.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class PayrollSummaryResponse {

    private Integer totalDoctors;
    private BigDecimal totalGrossEarnings;
    private List<PayrollResponse> payrolls;
}
