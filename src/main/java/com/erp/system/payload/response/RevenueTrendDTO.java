package com.erp.system.payload.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class RevenueTrendDTO {

    private String month;
    private BigDecimal revenue;
}
