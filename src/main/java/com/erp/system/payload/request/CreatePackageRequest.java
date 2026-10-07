package com.erp.system.payload.request;

import com.erp.system.constants.MessageKeyConstants;
import java.util.UUID;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class CreatePackageRequest {

    @NotBlank(message = MessageKeyConstants.PACKAGE_NAME_IS_REQUIRED)
    private String packageName;

    @NotNull(message = MessageKeyConstants.PACKAGE_PRICE_IS_REQUIRED)
    private BigDecimal price;

    @NotNull(message = "Active status is required")
    private Boolean active;

    @Valid
    private List<PackageTherapyDto> therapies;

    private UUID userId;
}
