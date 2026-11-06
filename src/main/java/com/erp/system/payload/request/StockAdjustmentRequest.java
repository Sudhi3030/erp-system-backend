package com.erp.system.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class StockAdjustmentRequest {

    @NotNull(message = "batch.is.required")
    private UUID batchId;

    @NotNull(message = "quantity.is.required")
    private Integer quantity; // Negative to reduce, positive to increase

    @NotBlank(message = "movement.type.is.required")
    private String movementType; // DAMAGE, EXPIRY, MANUAL_ADJUSTMENT

    @NotBlank(message = "reason.is.required")
    private String reason;

    private UUID userId;
}

