package com.erp.system.payload.request;

import com.erp.system.constants.MessageKeyConstants;
import jakarta.validation.constraints.NotBlank;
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
public class UpdateTherapyRequest {

    @NotNull(message = MessageKeyConstants.UUID_IS_REQUIRED)
    private UUID uuid;

    @NotBlank(message = MessageKeyConstants.THERAPY_NAME_IS_REQUIRED)
    private String name;

    @NotNull(message = MessageKeyConstants.THERAPY_DURATION_IS_REQUIRED)
    private Integer duration;

    @NotNull(message = MessageKeyConstants.THERAPY_PRICE_IS_REQUIRED)
    private BigDecimal price;

    @NotNull(message = "Active status is required")
    private Boolean active;

    private UUID userId;
}
