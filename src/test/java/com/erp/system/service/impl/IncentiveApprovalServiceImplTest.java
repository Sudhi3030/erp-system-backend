package com.erp.system.service.impl;

import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.payload.enums.IncentiveStatus;
import com.erp.system.payload.request.CreateIncentiveApprovalRequest;
import com.erp.system.payload.response.IncentiveApprovalResponse;
import com.erp.system.persistence.entity.DoctorEntity;
import com.erp.system.persistence.entity.IncentiveApprovalEntity;
import com.erp.system.persistence.repository.DoctorRepository;
import com.erp.system.persistence.repository.IncentiveApprovalRepository;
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
class IncentiveApprovalServiceImplTest {

    @Mock
    private IncentiveApprovalRepository incentiveApprovalRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @InjectMocks
    private IncentiveApprovalServiceImpl incentiveApprovalService;

    private IncentiveApprovalEntity approvalEntity;
    private IncentiveApprovalResponse approvalResponse;
    private DoctorEntity doctorEntity;
    private UUID approvalId;
    private UUID doctorId;

    @BeforeEach
    void setUp() {
        approvalId = UUID.randomUUID();
        doctorId = UUID.randomUUID();

        doctorEntity = new DoctorEntity();
        doctorEntity.setUuid(doctorId);
        doctorEntity.setSpeciality("General Physician");
        doctorEntity.setActive(true);

        approvalEntity = new IncentiveApprovalEntity();
        approvalEntity.setUuid(approvalId);
        approvalEntity.setDoctorId(doctorId);
        approvalEntity.setPeriod("2026-08");
        approvalEntity.setTotalRevenue(BigDecimal.valueOf(41600));
        approvalEntity.setTargetAmount(BigDecimal.valueOf(90000));
        approvalEntity.setIncentivePercentage(BigDecimal.valueOf(5.00));
        approvalEntity.setCalculatedIncentive(BigDecimal.valueOf(2080));
        approvalEntity.setStatus(IncentiveStatus.PENDING.name());
        approvalEntity.setActive(true);
        approvalEntity.setIsDelete(false);

        approvalResponse = IncentiveApprovalResponse.builder()
                .uuid(approvalId)
                .doctorId(doctorId)
                .doctorName("Dr. Ananya Sharma")
                .period("2026-08")
                .totalRevenue(BigDecimal.valueOf(41600))
                .targetAmount(BigDecimal.valueOf(90000))
                .incentivePercentage(BigDecimal.valueOf(5.00))
                .calculatedIncentive(BigDecimal.valueOf(2080))
                .status(IncentiveStatus.PENDING.name())
                .active(true)
                .createdAt(LocalDateTime.now())
                .modifiedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testGetAllIncentiveApprovals() {
        Mockito.when(incentiveApprovalRepository.findAllBySearchAndPagination(any(), any(), any(), Mockito.anyInt(), Mockito.anyLong()))
                .thenReturn(Flux.just(approvalResponse));

        Mockito.when(incentiveApprovalRepository.countBySearch(any(), any(), any()))
                .thenReturn(Mono.just(1L));

        StepVerifier.create(incentiveApprovalService.getAllIncentiveApprovals("Ananya", "PENDING", "2026-08", 0, 10))
                .assertNext(response -> {
                    assertNotNull(response);
                    assertNotNull(response.getResult());
                    List<IncentiveApprovalResponse> list = (List<IncentiveApprovalResponse>) response.getResult();
                    assertEquals(1, list.size());
                    assertEquals("Dr. Ananya Sharma", list.get(0).getDoctorName());
                    assertEquals(BigDecimal.valueOf(2080), list.get(0).getCalculatedIncentive());
                })
                .verifyComplete();
    }

    @Test
    void testGetIncentiveApprovalById_Success() {
        Mockito.when(incentiveApprovalRepository.findJoinedById(approvalId))
                .thenReturn(Mono.just(approvalResponse));

        StepVerifier.create(incentiveApprovalService.getIncentiveApprovalById(approvalId))
                .assertNext(response -> {
                    assertNotNull(response);
                    IncentiveApprovalResponse resp = (IncentiveApprovalResponse) response.getResult();
                    assertEquals("Dr. Ananya Sharma", resp.getDoctorName());
                    assertEquals("2026-08", resp.getPeriod());
                })
                .verifyComplete();
    }

    @Test
    void testGetIncentiveApprovalById_NotFound() {
        Mockito.when(incentiveApprovalRepository.findJoinedById(approvalId))
                .thenReturn(Mono.empty());

        StepVerifier.create(incentiveApprovalService.getIncentiveApprovalById(approvalId))
                .expectError(ResourceNotFoundException.class)
                .verify();
    }

    @Test
    void testGetIncentiveApprovalsByDoctorId_Success() {
        Mockito.when(doctorRepository.findById(doctorId))
                .thenReturn(Mono.just(doctorEntity));

        Mockito.when(incentiveApprovalRepository.findByDoctorIdAndIsDeleteFalse(doctorId))
                .thenReturn(Flux.just(approvalResponse));

        StepVerifier.create(incentiveApprovalService.getIncentiveApprovalsByDoctorId(doctorId))
                .assertNext(response -> {
                    assertNotNull(response);
                    List<IncentiveApprovalResponse> list = (List<IncentiveApprovalResponse>) response.getResult();
                    assertEquals(1, list.size());
                    assertEquals("Dr. Ananya Sharma", list.get(0).getDoctorName());
                })
                .verifyComplete();
    }

    @Test
    void testCreateIncentiveApproval_Success() {
        Mockito.when(doctorRepository.findById(doctorId))
                .thenReturn(Mono.just(doctorEntity));

        Mockito.when(incentiveApprovalRepository.save(any(IncentiveApprovalEntity.class)))
                .thenReturn(Mono.just(approvalEntity));

        CreateIncentiveApprovalRequest request = CreateIncentiveApprovalRequest.builder()
                .doctorId(doctorId)
                .period("2026-08")
                .totalRevenue(BigDecimal.valueOf(41600))
                .targetAmount(BigDecimal.valueOf(90000))
                .incentivePercentage(BigDecimal.valueOf(5.00))
                .calculatedIncentive(BigDecimal.valueOf(2080))
                .build();

        StepVerifier.create(incentiveApprovalService.createIncentiveApproval(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testApproveIncentive_Success() {
        Mockito.when(incentiveApprovalRepository.findById(approvalId))
                .thenReturn(Mono.just(approvalEntity));

        Mockito.when(incentiveApprovalRepository.save(any(IncentiveApprovalEntity.class)))
                .thenReturn(Mono.just(approvalEntity));

        StepVerifier.create(incentiveApprovalService.approveIncentive(approvalId, "Approved by admin"))
                .assertNext(response -> {
                    assertNotNull(response);
                    assertEquals(IncentiveStatus.APPROVED.name(), approvalEntity.getStatus());
                    assertEquals("Approved by admin", approvalEntity.getRemarks());
                    assertNotNull(approvalEntity.getActionDate());
                })
                .verifyComplete();
    }

    @Test
    void testRejectIncentive_Success() {
        Mockito.when(incentiveApprovalRepository.findById(approvalId))
                .thenReturn(Mono.just(approvalEntity));

        Mockito.when(incentiveApprovalRepository.save(any(IncentiveApprovalEntity.class)))
                .thenReturn(Mono.just(approvalEntity));

        StepVerifier.create(incentiveApprovalService.rejectIncentive(approvalId, "Target not achieved"))
                .assertNext(response -> {
                    assertNotNull(response);
                    assertEquals(IncentiveStatus.REJECTED.name(), approvalEntity.getStatus());
                    assertEquals("Target not achieved", approvalEntity.getRemarks());
                    assertNotNull(approvalEntity.getActionDate());
                })
                .verifyComplete();
    }

    @Test
    void testDeleteIncentiveApproval_Success() {
        Mockito.when(incentiveApprovalRepository.findById(approvalId))
                .thenReturn(Mono.just(approvalEntity));

        Mockito.when(incentiveApprovalRepository.save(any(IncentiveApprovalEntity.class)))
                .thenReturn(Mono.just(approvalEntity));

        StepVerifier.create(incentiveApprovalService.deleteIncentiveApproval(approvalId))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }
}
