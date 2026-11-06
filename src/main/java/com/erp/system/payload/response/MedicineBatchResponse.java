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
public class MedicineBatchResponse {

    private UUID uuid;
    private UUID medicineId;
    private String medicineName;
    private String batchNumber;
    private LocalDate expiryDate;
    private LocalDate manufacturingDate;
    private BigDecimal purchasePrice;
    private BigDecimal sellingPrice;
    private Integer initialQuantity;
    private Integer availableQuantity;
    private String supplierName;
    private String purchaseReference;
    private Boolean active;
    private Boolean isExpired;
    private Long daysUntilExpiry;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
}

