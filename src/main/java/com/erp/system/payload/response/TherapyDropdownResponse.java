package com.erp.system.payload.response;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class TherapyDropdownResponse {
    private UUID uuid;
    private String name;
    private java.math.BigDecimal price;
    private Integer duration;
}
