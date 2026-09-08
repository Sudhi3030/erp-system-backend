package com.erp.system.payload.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class IncentiveConfigResponse {

    private UUID uuid;

    private UUID doctorId;

    private String doctorName;

    private BigDecimal targetAmount;

    private BigDecimal incentivePercentage;

    private LocalDate effectiveDate;

    private Boolean active;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;
}
