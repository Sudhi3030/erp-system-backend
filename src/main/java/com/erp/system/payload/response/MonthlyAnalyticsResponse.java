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
public class MonthlyAnalyticsResponse {

    private List<RevenueTrendDTO> revenueTrend;
    private List<LeadSourceCountDTO> leadSources;
    private Long totalPatients;
    private BigDecimal totalPaidRevenue;
    private BigDecimal pendingUnpaidBalance;
}
