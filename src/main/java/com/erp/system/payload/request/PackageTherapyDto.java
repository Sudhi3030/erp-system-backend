package com.erp.system.payload.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class PackageTherapyDto {

    @NotNull(message = "Therapy ID is required")
    private UUID therapyId;

    @NotNull(message = "Quantity is required")
    private Integer quantity;
}
