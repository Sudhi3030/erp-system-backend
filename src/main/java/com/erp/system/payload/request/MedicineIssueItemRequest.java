package com.erp.system.payload.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class MedicineIssueItemRequest {

    @NotNull(message = "medicine.is.required")
    private UUID medicineId;

    private UUID batchId; // Optional: If null, automatic FIFO batch allocation is applied

    @NotNull(message = "quantity.is.required")
    @Min(value = 1, message = "quantity.must.be.greater.than.zero")
    private Integer quantity;

    private BigDecimal unitPrice; // Optional: If null, batch selling price is used
}

