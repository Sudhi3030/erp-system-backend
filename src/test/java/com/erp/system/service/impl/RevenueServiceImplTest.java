package com.erp.system.service.impl;

import com.erp.system.payload.response.DoctorRevenueResponse;
import com.erp.system.payload.response.OverallRevenueResponse;
import com.erp.system.payload.response.RevenueComparisonResponse;
import com.erp.system.persistence.custom.repository.RevenueCustomRepository;
import com.erp.system.service.revenue.impl.RevenueServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class RevenueServiceImplTest {

    @Mock
    private RevenueCustomRepository revenueCustomRepository;

    @InjectMocks
    private RevenueServiceImpl revenueService;

    private DoctorRevenueResponse doctorRevenueResponse;
    private RevenueComparisonResponse comparisonResponse;
    private UUID doctorId;

    @BeforeEach
    void setUp() {
        doctorId = UUID.randomUUID();

        doctorRevenueResponse = DoctorRevenueResponse.builder()
                .doctorId(doctorId)
                .doctorName("Dr. Ananya Sharma")
                .period("this_month")
                .completedAppointments(10L)
                .totalRevenue(BigDecimal.valueOf(43600.00))
                .build();

        comparisonResponse = RevenueComparisonResponse.builder()
                .rank(1)
                .doctorId(doctorId)
                .doctorName("Dr. Ananya Sharma")
                .generatedRevenue(BigDecimal.valueOf(43600.00))
                .completedAppointments(10L)
                .build();
    }

    @Test
    void testGetDoctorRevenueReport() {
        Mockito.when(revenueCustomRepository.getDoctorRevenueReport(any(), anyString()))
                .thenReturn(Flux.just(doctorRevenueResponse));

        StepVerifier.create(revenueService.getDoctorRevenueReport(doctorId, "this_month"))
                .assertNext(response -> {
                    assertNotNull(response);
                    List<DoctorRevenueResponse> list = (List<DoctorRevenueResponse>) response.getResult();
                    assertEquals(1, list.size());
                    assertEquals("Dr. Ananya Sharma", list.get(0).getDoctorName());
                    assertEquals(BigDecimal.valueOf(43600.00), list.get(0).getTotalRevenue());
                })
                .verifyComplete();
    }

    @Test
    void testGetRevenueComparison() {
        Mockito.when(revenueCustomRepository.getRevenueComparison(anyString()))
                .thenReturn(Flux.just(comparisonResponse));

        StepVerifier.create(revenueService.getRevenueComparison("month"))
                .assertNext(response -> {
                    assertNotNull(response);
                    List<RevenueComparisonResponse> list = (List<RevenueComparisonResponse>) response.getResult();
                    assertEquals(1, list.size());
                    assertEquals(1, list.get(0).getRank());
                    assertEquals("Dr. Ananya Sharma", list.get(0).getDoctorName());
                    assertEquals(BigDecimal.valueOf(43600.00), list.get(0).getGeneratedRevenue());
                })
                .verifyComplete();
    }

    @Test
    void testGetOverallRevenue() {
        Mockito.when(revenueCustomRepository.getDoctorRevenueReport(null, "all"))
                .thenReturn(Flux.just(doctorRevenueResponse));

        StepVerifier.create(revenueService.getOverallRevenue("all"))
                .assertNext(response -> {
                    assertNotNull(response);
                    OverallRevenueResponse overall = (OverallRevenueResponse) response.getResult();
                    assertEquals(BigDecimal.valueOf(43600.00), overall.getTotalRevenue());
                })
                .verifyComplete();
    }
}
