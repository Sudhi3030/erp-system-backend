package com.erp.system.payload.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class IncludedTherapyResponseDto {

    private UUID therapyId;
    private String therapyName;
    private Integer duration;
    private BigDecimal price;
    private Integer quantity;
}
