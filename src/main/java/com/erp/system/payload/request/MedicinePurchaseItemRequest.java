package com.erp.system.payload.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class MedicinePurchaseItemRequest {

    @NotNull(message = "medicine.is.required")
    private UUID medicineId;

    @NotBlank(message = "batch.number.is.required")
    private String batchNumber;

    @NotNull(message = "expiry.date.is.required")
    private LocalDate expiryDate;

    private LocalDate manufacturingDate;

    @NotNull(message = "quantity.is.required")
    @Min(value = 1, message = "quantity.must.be.greater.than.zero")
    private Integer quantity;

    @NotNull(message = "purchase.price.is.required")
    private BigDecimal purchasePrice;

    private BigDecimal sellingPrice;
}

