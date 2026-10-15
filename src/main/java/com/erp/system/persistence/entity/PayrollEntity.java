package com.erp.system.persistence.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@Table("payroll")
public class PayrollEntity extends BasicEntity {

    @Id
    private UUID uuid;

    private UUID doctorId;

    private String period; // e.g. "2026-09"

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

    private String status; // 'Pending Review', 'Approved', 'Paid'

    private LocalDateTime generatedAt;

    private String generatedBy;

    private Boolean active;
}
