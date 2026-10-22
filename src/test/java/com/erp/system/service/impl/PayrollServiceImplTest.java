package com.erp.system.service.impl;

import com.erp.system.payload.request.CreatePayrollRequest;
import com.erp.system.payload.request.UpdatePayrollStatusRequest;
import com.erp.system.payload.response.PayrollResponse;
import com.erp.system.payload.response.PayrollSummaryResponse;
import com.erp.system.persistence.custom.repository.PayrollCustomRepository;
import com.erp.system.persistence.entity.DoctorEntity;
import com.erp.system.persistence.entity.PayrollEntity;
import com.erp.system.persistence.repository.DoctorRepository;
import com.erp.system.persistence.repository.PayrollRepository;
import com.erp.system.service.payroll.impl.PayrollServiceImpl;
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
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class PayrollServiceImplTest {

    @Mock
    private PayrollRepository payrollRepository;

    @Mock
    private PayrollCustomRepository payrollCustomRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private com.erp.system.mapper.PayrollMapper payrollMapper;

    @InjectMocks
    private PayrollServiceImpl payrollService;

    private PayrollEntity payrollEntity;
    private PayrollResponse payrollResponse;
    private DoctorEntity doctorEntity;
    private UUID payrollId;
    private UUID doctorId;

    @BeforeEach
    void setUp() {
        payrollId = UUID.randomUUID();
        doctorId = UUID.randomUUID();

        doctorEntity = new DoctorEntity();
        doctorEntity.setUuid(doctorId);
        doctorEntity.setSalary(BigDecimal.valueOf(45000.00));
        doctorEntity.setActive(true);

        payrollEntity = new PayrollEntity();
        payrollEntity.setUuid(payrollId);
        payrollEntity.setDoctorId(doctorId);
        payrollEntity.setPeriod("2026-09");
        payrollEntity.setBaseSalary(BigDecimal.valueOf(45000.00));
        payrollEntity.setTotalIncentive(BigDecimal.valueOf(8000.00));
        payrollEntity.setGrossEarnings(BigDecimal.valueOf(53000.00));
        payrollEntity.setConsultationRevenue(BigDecimal.valueOf(40000.00));
        payrollEntity.setConsultationIncentive(BigDecimal.valueOf(4000.00));
        payrollEntity.setTreatmentRevenue(BigDecimal.ZERO);
        payrollEntity.setTreatmentIncentive(BigDecimal.ZERO);
        payrollEntity.setPackageRevenue(BigDecimal.valueOf(50000.00));
        payrollEntity.setPackageIncentive(BigDecimal.valueOf(2500.00));
        payrollEntity.setTotalRevenueIncentive(BigDecimal.valueOf(6500.00));
        payrollEntity.setFollowUpCount(10);
        payrollEntity.setFollowUpIncentive(BigDecimal.valueOf(1000.00));
        payrollEntity.setSocialCount(1);
        payrollEntity.setSocialIncentive(BigDecimal.valueOf(500.00));
        payrollEntity.setTotalActivityIncentive(BigDecimal.valueOf(1500.00));
        payrollEntity.setStatus("Pending Review");
        payrollEntity.setGeneratedAt(LocalDateTime.now());
        payrollEntity.setGeneratedBy("System");
        payrollEntity.setActive(true);
        payrollEntity.setIsDelete(false);

        payrollResponse = PayrollResponse.builder()
                .uuid(payrollId)
                .doctorId(doctorId)
                .doctorName("Dr. Ananya Sharma")
                .period("2026-09")
                .baseSalary(BigDecimal.valueOf(45000.00))
                .totalIncentive(BigDecimal.valueOf(8000.00))
                .grossEarnings(BigDecimal.valueOf(53000.00))
                .consultationRevenue(BigDecimal.valueOf(40000.00))
                .consultationIncentive(BigDecimal.valueOf(4000.00))
                .treatmentRevenue(BigDecimal.ZERO)
                .treatmentIncentive(BigDecimal.ZERO)
                .packageRevenue(BigDecimal.valueOf(50000.00))
                .packageIncentive(BigDecimal.valueOf(2500.00))
                .totalRevenueIncentive(BigDecimal.valueOf(6500.00))
                .followUpCount(10)
                .followUpIncentive(BigDecimal.valueOf(1000.00))
                .socialCount(1)
                .socialIncentive(BigDecimal.valueOf(500.00))
                .totalActivityIncentive(BigDecimal.valueOf(1500.00))
                .status("Pending Review")
                .generatedAt(LocalDateTime.now())
                .generatedBy("System")
                .active(true)
                .createdAt(LocalDateTime.now())
                .modifiedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testGetAllPayrolls() {
        org.springframework.data.domain.Page<PayrollResponse> page =
                new org.springframework.data.domain.PageImpl<>(List.of(payrollResponse), org.springframework.data.domain.PageRequest.of(0, 10), 1L);

        Mockito.when(payrollCustomRepository.getPayrollList(any(), any(), any(), Mockito.anyInt(), Mockito.anyInt()))
                .thenReturn(Mono.just(page));

        StepVerifier.create(payrollService.getAllPayrolls(null, "2026-09", null, 0, 10))
                .assertNext(response -> {
                    assertNotNull(response);
                    List<PayrollResponse> list = (List<PayrollResponse>) response.getResult();
                    assertEquals(1, list.size());
                    assertEquals("Dr. Ananya Sharma", list.get(0).getDoctorName());
                    assertEquals(BigDecimal.valueOf(53000.00), list.get(0).getGrossEarnings());
                })
                .verifyComplete();
    }

    @Test
    void testGetPayrollById_Success() {
        Mockito.when(payrollCustomRepository.getPayrollJoinedById(payrollId))
                .thenReturn(Mono.just(payrollResponse));

        StepVerifier.create(payrollService.getPayrollById(payrollId))
                .assertNext(response -> {
                    assertNotNull(response);
                    PayrollResponse resp = (PayrollResponse) response.getResult();
                    assertEquals("Dr. Ananya Sharma", resp.getDoctorName());
                    assertEquals(BigDecimal.valueOf(45000.00), resp.getBaseSalary());
                    assertEquals(BigDecimal.valueOf(6500.00), resp.getTotalRevenueIncentive());
                    assertEquals(BigDecimal.valueOf(1500.00), resp.getTotalActivityIncentive());
                })
                .verifyComplete();
    }

    @Test
    void testGetPayrollSummary() {
        org.springframework.data.domain.Page<PayrollResponse> page =
                new org.springframework.data.domain.PageImpl<>(List.of(payrollResponse), org.springframework.data.domain.PageRequest.of(0, 10), 1L);

        Mockito.when(payrollCustomRepository.getPayrollList(any(), any(), any(), Mockito.anyInt(), Mockito.anyInt()))
                .thenReturn(Mono.just(page));

        StepVerifier.create(payrollService.getPayrollSummary(null, "2026-09", null))
                .assertNext(response -> {
                    assertNotNull(response);
                    PayrollSummaryResponse summary = (PayrollSummaryResponse) response.getResult();
                    assertEquals(1, summary.getTotalDoctors());
                    assertEquals(BigDecimal.valueOf(53000.00), summary.getTotalGrossEarnings());
                })
                .verifyComplete();
    }

    @Test
    void testCreateOrUpdatePayroll_Success() {
        Mockito.when(doctorRepository.findById(doctorId))
                .thenReturn(Mono.just(doctorEntity));

        Mockito.when(payrollRepository.findByDoctorIdAndPeriodAndIsDeleteFalse(doctorId, "2026-09"))
                .thenReturn(Mono.empty());

        Mockito.when(payrollRepository.save(any(PayrollEntity.class)))
                .thenReturn(Mono.just(payrollEntity));

        Mockito.when(payrollMapper.toEntity(any(CreatePayrollRequest.class)))
                .thenReturn(payrollEntity);

        CreatePayrollRequest request = CreatePayrollRequest.builder()
                .doctorId(doctorId)
                .period("2026-09")
                .baseSalary(BigDecimal.valueOf(45000.00))
                .consultationRevenue(BigDecimal.valueOf(40000.00))
                .consultationIncentive(BigDecimal.valueOf(4000.00))
                .packageRevenue(BigDecimal.valueOf(50000.00))
                .packageIncentive(BigDecimal.valueOf(2500.00))
                .followUpCount(10)
                .followUpIncentive(BigDecimal.valueOf(1000.00))
                .socialCount(1)
                .socialIncentive(BigDecimal.valueOf(500.00))
                .build();

        StepVerifier.create(payrollService.createOrUpdatePayroll(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testUpdatePayrollStatus_Approved() {
        Mockito.when(payrollRepository.findById(payrollId))
                .thenReturn(Mono.just(payrollEntity));

        Mockito.when(payrollRepository.save(any(PayrollEntity.class)))
                .thenReturn(Mono.just(payrollEntity));

        UpdatePayrollStatusRequest request = UpdatePayrollStatusRequest.builder()
                .uuid(payrollId)
                .status("Approved")
                .build();

        StepVerifier.create(payrollService.updatePayrollStatus(request))
                .assertNext(response -> {
                    assertNotNull(response);
                    assertEquals("Approved", payrollEntity.getStatus());
                })
                .verifyComplete();
    }
}
