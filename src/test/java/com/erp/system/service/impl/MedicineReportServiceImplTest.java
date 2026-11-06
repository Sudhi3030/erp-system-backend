package com.erp.system.service.impl;

import com.erp.system.payload.response.MedicineRevenueReportResponse;
import com.erp.system.payload.response.MedicineStockValuationResponse;
import com.erp.system.persistence.custom.repository.MedicineCustomRepository;
import com.erp.system.service.medicine.impl.MedicineReportServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class MedicineReportServiceImplTest {

    @Mock
    private MedicineCustomRepository customRepository;

    @InjectMocks
    private MedicineReportServiceImpl reportService;

    @Test
    void testGetStockValuation() {
        MedicineStockValuationResponse valuation = MedicineStockValuationResponse.builder()
                .totalMedicinesCount(15L)
                .totalActiveBatchesCount(25L)
                .totalQuantityInStock(1500L)
                .totalValuationAtCost(BigDecimal.valueOf(15000))
                .totalValuationAtSellingPrice(BigDecimal.valueOf(22500))
                .potentialProfit(BigDecimal.valueOf(7500))
                .build();

        Mockito.when(customRepository.getStockValuation()).thenReturn(Mono.just(valuation));

        StepVerifier.create(reportService.getStockValuation())
                .expectNextMatches(resp -> resp.getResult() != null)
                .verifyComplete();
    }

    @Test
    void testGetRevenueReport() {
        MedicineRevenueReportResponse report = MedicineRevenueReportResponse.builder()
                .period("this_month")
                .medicineSalesRevenue(BigDecimal.valueOf(5000))
                .medicineCogs(BigDecimal.valueOf(3000))
                .medicineGrossProfit(BigDecimal.valueOf(2000))
                .totalPurchases(BigDecimal.valueOf(10000))
                .totalIssuesCount(20L)
                .totalItemsSold(100L)
                .build();

        Mockito.when(customRepository.getRevenueReport(any(), any(), any())).thenReturn(Mono.just(report));

        StepVerifier.create(reportService.getRevenueReport("this_month", null, null))
                .expectNextMatches(resp -> resp.getResult() != null)
                .verifyComplete();
    }
}

