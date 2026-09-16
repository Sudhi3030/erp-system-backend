package com.erp.system.payload.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class OverallRevenueResponse {

    private BigDecimal totalRevenue;
    private BigDecimal pendingPayments;
    private Long totalPatients;
    private Long pendingFollowUps;
    private String period;
}
