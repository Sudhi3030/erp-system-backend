package com.erp.system.payload.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class PayrollResponse {

    private UUID uuid;
    private UUID doctorId;
    private String doctorName;
    private String period;
    private BigDecimal baseSalary;
    private BigDecimal totalIncentive;
    private BigDecimal grossEarnings;

    private BigDecimal consultationRevenue;
    private BigDecimal consultationIncentive;
    private BigDecimal treatmentRevenue;
    private BigDecimal treatmentIncentive;
    private BigDecimal packageRevenue;
    private BigDecimal packageIncentive;
    private BigDecimal totalRevenueIncentive;

    private Integer followUpCount;
    private BigDecimal followUpIncentive;
    private Integer socialCount;
    private BigDecimal socialIncentive;
    private BigDecimal totalActivityIncentive;

    private String status;
    private LocalDateTime generatedAt;
    private String generatedBy;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
}
