package com.erp.system.payload.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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
public class CreateMedicinePurchaseRequest {

    private String supplierName;

    @NotBlank(message = "invoice.number.is.required")
    private String invoiceNumber;

    @NotNull(message = "date.is.required")
    private LocalDate purchaseDate;

    private BigDecimal discount;

    private BigDecimal tax;

    private String paymentStatus;

    private String notes;

    @NotEmpty(message = "items.are.required")
    @Valid
    private List<MedicinePurchaseItemRequest> items;

    private UUID userId;
}

