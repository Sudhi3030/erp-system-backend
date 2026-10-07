package com.erp.system.payload.request;

import com.erp.system.constants.MessageKeyConstants;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class UpdateIncentiveConfigRequest {

    @NotNull(message = MessageKeyConstants.UUID_IS_REQUIRED)
    private UUID uuid;

    @NotNull(message = MessageKeyConstants.DOCTOR_IS_REQUIRED)
    private UUID doctorId;

    @NotNull(message = MessageKeyConstants.TARGET_AMOUNT_IS_REQUIRED)
    private BigDecimal targetAmount;

    @NotNull(message = MessageKeyConstants.INCENTIVE_PERCENTAGE_IS_REQUIRED)
    private BigDecimal incentivePercentage;

    @NotNull(message = MessageKeyConstants.EFFECTIVE_DATE_IS_REQUIRED)
    private LocalDate effectiveDate;

    private Boolean active;

    private UUID userId;
}
