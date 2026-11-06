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
public class MedicineStockMovementResponse {

    private UUID uuid;
    private UUID medicineId;
    private String medicineName;
    private UUID batchId;
    private String batchNumber;
    private String movementType;
    private Integer quantity;
    private Integer balanceAfter;
    private BigDecimal unitPrice;
    private UUID referenceId;
    private String referenceType;
    private String reason;
    private LocalDateTime createdAt;
}

