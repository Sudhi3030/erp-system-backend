package com.erp.system.payload.request;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class TherapyAssignmentItemRequest {
    private UUID therapyId;
    private Integer sessions;
    private BigDecimal price;
    private UUID medicineId;
    private Integer quantity;
    private BigDecimal medicinePrice;
}
