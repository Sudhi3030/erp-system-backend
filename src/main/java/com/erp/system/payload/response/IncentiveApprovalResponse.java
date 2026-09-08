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
public class IncentiveApprovalResponse {

    private UUID uuid;

    private UUID doctorId;

    private String doctorName;

    private String period;

    private BigDecimal totalRevenue;

    private BigDecimal targetAmount;

    private BigDecimal incentivePercentage;

    private BigDecimal calculatedIncentive;

    private String status;

    private String remarks;

    private UUID actionBy;

    private LocalDateTime actionDate;

    private Boolean active;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;
}
