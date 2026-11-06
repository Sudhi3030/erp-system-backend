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
public class MedicineIssueResponse {

    private UUID uuid;
    private String issueNumber;
    private UUID patientId;
    private String patientName;
    private UUID consultationId;
    private UUID invoiceId;
    private String invoiceNumber;
    private LocalDate issueDate;
    private BigDecimal totalAmount;
    private BigDecimal totalCogs;
    private String status;
    private String notes;
    private List<IssueItemDetail> items;
    private LocalDateTime createdAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @ToString
    public static class IssueItemDetail {
        private UUID uuid;
        private UUID medicineId;
        private String medicineName;
        private UUID batchId;
        private String batchNumber;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal costPrice;
        private BigDecimal totalPrice;
    }
}

