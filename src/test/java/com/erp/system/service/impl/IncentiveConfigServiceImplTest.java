package com.erp.system.service.impl;

import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.payload.request.CreateIncentiveConfigRequest;
import com.erp.system.payload.request.UpdateIncentiveConfigRequest;
import com.erp.system.payload.response.IncentiveConfigResponse;
import com.erp.system.persistence.custom.repository.IncentiveConfigCustomRepository;
import com.erp.system.persistence.entity.DoctorEntity;
import com.erp.system.persistence.entity.IncentiveConfigEntity;
import com.erp.system.persistence.repository.DoctorRepository;
import com.erp.system.persistence.repository.IncentiveConfigRepository;
import com.erp.system.service.incentive.impl.IncentiveConfigServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class IncentiveConfigServiceImplTest {

    @Mock
    private IncentiveConfigRepository incentiveConfigRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private IncentiveConfigCustomRepository incentiveConfigCustomRepository;

    @InjectMocks
    private IncentiveConfigServiceImpl incentiveConfigService;

    private IncentiveConfigEntity configEntity;
    private IncentiveConfigResponse configResponse;
    private DoctorEntity doctorEntity;
    private UUID configId;
    private UUID doctorId;

    @BeforeEach
    void setUp() {
        configId = UUID.randomUUID();
        doctorId = UUID.randomUUID();

        doctorEntity = new DoctorEntity();
        doctorEntity.setUuid(doctorId);
        doctorEntity.setSpeciality("Cardiology");
        doctorEntity.setActive(true);

        configEntity = new IncentiveConfigEntity();
        configEntity.setUuid(configId);
        configEntity.setDoctorId(doctorId);
        configEntity.setTargetAmount(BigDecimal.valueOf(75000));
        configEntity.setIncentivePercentage(BigDecimal.valueOf(5.00));
        configEntity.setEffectiveDate(LocalDate.of(2026, 1, 1));
        configEntity.setActive(true);
        configEntity.setIsDelete(false);

        configResponse = IncentiveConfigResponse.builder()
                .uuid(configId)
                .doctorId(doctorId)
                .doctorName("Dr. Ananya Sharma")
                .targetAmount(BigDecimal.valueOf(75000))
                .incentivePercentage(BigDecimal.valueOf(5.00))
                .effectiveDate(LocalDate.of(2026, 1, 1))
                .active(true)
                .createdAt(LocalDateTime.now())
                .modifiedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testGetAllIncentiveConfigs() {
        Page<IncentiveConfigResponse> page = new PageImpl<>(List.of(configResponse), PageRequest.of(0, 10), 1L);
        Mockito.when(incentiveConfigCustomRepository.getIncentiveConfigList(any(), Mockito.anyInt(), Mockito.anyInt()))
                .thenReturn(Mono.just(page));

        StepVerifier.create(incentiveConfigService.getAllIncentiveConfigs("Ananya", 0, 10))
                .assertNext(response -> {
                    assertNotNull(response);
                    assertNotNull(response.getResult());
                    List<IncentiveConfigResponse> list = (List<IncentiveConfigResponse>) response.getResult();
                    assertEquals(1, list.size());
                    assertEquals("Dr. Ananya Sharma", list.get(0).getDoctorName());
                })
                .verifyComplete();
    }

    @Test
    void testGetIncentiveConfigById_Success() {
        Mockito.when(incentiveConfigRepository.findJoinedById(configId))
                .thenReturn(Mono.just(configResponse));

        StepVerifier.create(incentiveConfigService.getIncentiveConfigById(configId))
                .assertNext(response -> {
                    assertNotNull(response);
                    IncentiveConfigResponse resp = (IncentiveConfigResponse) response.getResult();
                    assertEquals("Dr. Ananya Sharma", resp.getDoctorName());
                    assertEquals(BigDecimal.valueOf(75000), resp.getTargetAmount());
                })
                .verifyComplete();
    }

    @Test
    void testGetIncentiveConfigById_NotFound() {
        Mockito.when(incentiveConfigRepository.findJoinedById(configId))
                .thenReturn(Mono.empty());

        StepVerifier.create(incentiveConfigService.getIncentiveConfigById(configId))
                .expectError(ResourceNotFoundException.class)
                .verify();
    }

    @Test
    void testGetIncentiveConfigsByDoctorId_Success() {
        Mockito.when(doctorRepository.findById(doctorId))
                .thenReturn(Mono.just(doctorEntity));

        Mockito.when(incentiveConfigRepository.findByDoctorIdAndIsDeleteFalse(doctorId))
                .thenReturn(Flux.just(configResponse));

        StepVerifier.create(incentiveConfigService.getIncentiveConfigsByDoctorId(doctorId))
                .assertNext(response -> {
                    assertNotNull(response);
                    List<IncentiveConfigResponse> list = (List<IncentiveConfigResponse>) response.getResult();
                    assertEquals(1, list.size());
                    assertEquals("Dr. Ananya Sharma", list.get(0).getDoctorName());
                })
                .verifyComplete();
    }

    @Test
    void testCreateIncentiveConfig_Success() {
        Mockito.when(doctorRepository.findById(doctorId))
                .thenReturn(Mono.just(doctorEntity));

        Mockito.when(incentiveConfigRepository.save(any(IncentiveConfigEntity.class)))
                .thenReturn(Mono.just(configEntity));

        CreateIncentiveConfigRequest request = CreateIncentiveConfigRequest.builder()
                .doctorId(doctorId)
                .targetAmount(BigDecimal.valueOf(75000))
                .incentivePercentage(BigDecimal.valueOf(5.00))
                .effectiveDate(LocalDate.of(2026, 1, 1))
                .build();

        StepVerifier.create(incentiveConfigService.createIncentiveConfig(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testCreateIncentiveConfig_DoctorNotFound() {
        Mockito.when(doctorRepository.findById(doctorId))
                .thenReturn(Mono.empty());

        CreateIncentiveConfigRequest request = CreateIncentiveConfigRequest.builder()
                .doctorId(doctorId)
                .targetAmount(BigDecimal.valueOf(75000))
                .incentivePercentage(BigDecimal.valueOf(5.00))
                .effectiveDate(LocalDate.of(2026, 1, 1))
                .build();

        StepVerifier.create(incentiveConfigService.createIncentiveConfig(request))
                .expectError(ResourceNotFoundException.class)
                .verify();
    }

    @Test
    void testUpdateIncentiveConfig_Success() {
        Mockito.when(incentiveConfigRepository.findById(configId))
                .thenReturn(Mono.just(configEntity));

        Mockito.when(doctorRepository.findById(doctorId))
                .thenReturn(Mono.just(doctorEntity));

        Mockito.when(incentiveConfigRepository.save(any(IncentiveConfigEntity.class)))
                .thenReturn(Mono.just(configEntity));

        UpdateIncentiveConfigRequest request = UpdateIncentiveConfigRequest.builder()
                .uuid(configId)
                .doctorId(doctorId)
                .targetAmount(BigDecimal.valueOf(85000))
                .incentivePercentage(BigDecimal.valueOf(6.00))
                .effectiveDate(LocalDate.of(2026, 2, 1))
                .active(true)
                .build();

        StepVerifier.create(incentiveConfigService.updateIncentiveConfig(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testDeleteIncentiveConfig_Success() {
        Mockito.when(incentiveConfigRepository.findById(configId))
                .thenReturn(Mono.just(configEntity));

        Mockito.when(incentiveConfigRepository.save(any(IncentiveConfigEntity.class)))
                .thenReturn(Mono.just(configEntity));

        StepVerifier.create(incentiveConfigService.deleteIncentiveConfig(configId))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }
}
