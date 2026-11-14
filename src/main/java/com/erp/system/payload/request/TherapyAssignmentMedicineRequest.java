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
public class TherapyAssignmentMedicineRequest {
    private UUID medicineId;
    private UUID batchId;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal unitPrice;
}

