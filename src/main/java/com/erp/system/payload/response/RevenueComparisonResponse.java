package com.erp.system.payload.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class RevenueComparisonResponse {

    private Integer rank;
    private UUID doctorId;
    private String doctorName;
    private BigDecimal generatedRevenue;
    private Long completedAppointments;
}
