package com.erp.system.payload.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class CreateMedicineIssueRequest {

    @NotNull(message = "patient.is.required")
    private UUID patientId;

    private UUID consultationId;

    private LocalDate issueDate;

    private String notes;

    @NotEmpty(message = "items.are.required")
    @Valid
    private List<MedicineIssueItemRequest> items;

    @Builder.Default
    private Boolean createInvoice = true;

    private BigDecimal discount;

    private BigDecimal paidAmount; // Optional immediate payment amount

    private String paymentMethod; // CASH, CARD, UPI, BANK_TRANSFER

    private String transactionId;

    private UUID userId;
}

