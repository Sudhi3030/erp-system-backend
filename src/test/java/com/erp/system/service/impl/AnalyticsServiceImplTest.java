package com.erp.system.service.impl;

import com.erp.system.payload.response.LeadSourceCountDTO;
import com.erp.system.payload.response.MonthlyAnalyticsResponse;
import com.erp.system.payload.response.RevenueTrendDTO;
import com.erp.system.persistence.custom.repository.AnalyticsCustomRepository;
import com.erp.system.service.analytics.impl.AnalyticsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceImplTest {

    @Mock
    private AnalyticsCustomRepository analyticsCustomRepository;

    @InjectMocks
    private AnalyticsServiceImpl analyticsService;

    private RevenueTrendDTO revenueTrendDTO;
    private LeadSourceCountDTO leadSourceCountDTO;

    @BeforeEach
    void setUp() {
        revenueTrendDTO = RevenueTrendDTO.builder()
                .month("Jan")
                .revenue(BigDecimal.valueOf(10000.00))
                .build();

        leadSourceCountDTO = LeadSourceCountDTO.builder()
                .source("Instagram")
                .count(45L)
                .build();
    }

    @Test
    void testGetMonthlyAnalytics() {
        Mockito.when(analyticsCustomRepository.getRevenueTrend())
                .thenReturn(Flux.just(revenueTrendDTO));

        Mockito.when(analyticsCustomRepository.getLeadSourceBreakdown())
                .thenReturn(Flux.just(leadSourceCountDTO));

        Mockito.when(analyticsCustomRepository.getTotalPatientsCount())
                .thenReturn(Mono.just(8L));

        Mockito.when(analyticsCustomRepository.getTotalPaidRevenue())
                .thenReturn(Mono.just(BigDecimal.valueOf(43600.00)));

        Mockito.when(analyticsCustomRepository.getPendingUnpaidBalance())
                .thenReturn(Mono.just(BigDecimal.ZERO));

        StepVerifier.create(analyticsService.getMonthlyAnalytics())
                .assertNext(response -> {
                    assertNotNull(response);
                    MonthlyAnalyticsResponse analytics = (MonthlyAnalyticsResponse) response.getResult();
                    assertEquals(1, analytics.getRevenueTrend().size());
                    assertEquals("Jan", analytics.getRevenueTrend().get(0).getMonth());
                    assertEquals(1, analytics.getLeadSources().size());
                    assertEquals("Instagram", analytics.getLeadSources().get(0).getSource());
                    assertEquals(8L, analytics.getTotalPatients());
                    assertEquals(BigDecimal.valueOf(43600.00), analytics.getTotalPaidRevenue());
                    assertEquals(BigDecimal.ZERO, analytics.getPendingUnpaidBalance());
                })
                .verifyComplete();
    }
}
