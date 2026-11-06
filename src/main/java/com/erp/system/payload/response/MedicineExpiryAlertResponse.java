package com.erp.system.payload.response;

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
public class MedicineExpiryAlertResponse {

    private UUID batchId;
    private UUID medicineId;
    private String medicineName;
    private String batchNumber;
    private LocalDate expiryDate;
    private Integer availableQuantity;
    private BigDecimal purchasePrice;
    private Long daysRemaining;
    private String alertCategory; // EXPIRED, EXPIRING_30_DAYS, EXPIRING_60_DAYS, EXPIRING_90_DAYS
}

