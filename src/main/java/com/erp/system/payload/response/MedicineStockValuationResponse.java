package com.erp.system.payload.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class MedicineStockValuationResponse {

    private Long totalMedicinesCount;
    private Long totalActiveBatchesCount;
    private Long totalQuantityInStock;
    private BigDecimal totalValuationAtCost;
    private BigDecimal totalValuationAtSellingPrice;
    private BigDecimal potentialProfit;
}

