package com.erp.system.payload.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class MedicinePurchaseResponse {

    private UUID uuid;
    private String supplierName;
    private String invoiceNumber;
    private LocalDate purchaseDate;
    private BigDecimal subtotal;
    private BigDecimal tax;
    private BigDecimal discount;
    private BigDecimal totalAmount;
    private String paymentStatus;
    private String notes;
    private List<PurchaseItemDetail> items;
    private LocalDateTime createdAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @ToString
    public static class PurchaseItemDetail {
        private UUID uuid;
        private UUID medicineId;
        private String medicineName;
        private String batchNumber;
        private LocalDate expiryDate;
        private LocalDate manufacturingDate;
        private Integer quantity;
        private BigDecimal purchasePrice;
        private BigDecimal sellingPrice;
        private BigDecimal totalAmount;
    }
}

