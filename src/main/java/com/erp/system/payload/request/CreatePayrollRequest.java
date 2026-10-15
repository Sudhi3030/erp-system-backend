package com.erp.system.payload.request;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreatePayrollRequest {

    private UUID doctorId;
    private String period; // e.g. "2026-09"
    private BigDecimal baseSalary;
    private BigDecimal consultationRevenue;
    private BigDecimal consultationIncentive;
    private BigDecimal treatmentRevenue;
    private BigDecimal treatmentIncentive;
    private BigDecimal packageRevenue;
    private BigDecimal packageIncentive;
    private Integer followUpCount;
    private BigDecimal followUpIncentive;
    private Integer socialCount;
    private BigDecimal socialIncentive;
    private String status;

    private UUID userId;
}
