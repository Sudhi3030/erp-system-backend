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
@Table("incentive_approval")
public class IncentiveApprovalEntity extends BasicEntity {

    @Id
    private UUID uuid;

    private UUID doctorId;

    private String period; // e.g. "2026-08"

    private BigDecimal totalRevenue;

    private BigDecimal targetAmount;

    private BigDecimal incentivePercentage;

    private BigDecimal calculatedIncentive;

    private String status; // "PENDING", "APPROVED", "REJECTED"

    private String remarks;

    private UUID actionBy;

    private LocalDateTime actionDate;
}
