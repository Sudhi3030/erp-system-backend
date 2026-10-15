package com.erp.system.payload.request;

import com.erp.system.constants.MessageKeyConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class CreateIncentiveApprovalRequest {

    @NotNull(message = MessageKeyConstants.DOCTOR_IS_REQUIRED)
    private UUID doctorId;

    @NotBlank(message = MessageKeyConstants.PERIOD_IS_REQUIRED)
    private String period;

    @NotNull(message = MessageKeyConstants.TOTAL_REVENUE_IS_REQUIRED)
    private BigDecimal totalRevenue;

    @NotNull(message = MessageKeyConstants.TARGET_AMOUNT_IS_REQUIRED)
    private BigDecimal targetAmount;

    private BigDecimal incentivePercentage;

    @NotNull(message = MessageKeyConstants.CALCULATED_INCENTIVE_IS_REQUIRED)
    private BigDecimal calculatedIncentive;

    private String remarks;

    private UUID userId;
}
