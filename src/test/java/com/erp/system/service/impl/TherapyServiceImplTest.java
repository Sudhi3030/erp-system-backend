package com.erp.system.service.impl;

import com.erp.system.payload.request.CreateTherapyRequest;
import com.erp.system.payload.request.UpdateTherapyRequest;
import com.erp.system.payload.response.TherapyResponse;
import com.erp.system.persistence.entity.TherapyEntity;
import com.erp.system.persistence.repository.TherapyRepository;
import com.erp.system.service.therapy.TherapyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

@SpringBootTest
class TherapyServiceImplTest {

    @Autowired
    private TherapyService therapyService;

    @MockBean
    private TherapyRepository therapyRepository;

    @MockBean
    private com.erp.system.persistence.custom.repository.TherapyCustomRepository therapyCustomRepository;

    private TherapyEntity therapyEntity;
    private UUID therapyId;

    @BeforeEach
    void setUp() {
        therapyId = UUID.randomUUID();

        therapyEntity = new TherapyEntity();
        therapyEntity.setUuid(therapyId);
        therapyEntity.setName("Acupuncture");
        therapyEntity.setDuration(45);
        therapyEntity.setPrice(BigDecimal.valueOf(1200.00));
        therapyEntity.setActive(true);
        therapyEntity.setIsDelete(false);
    }

    @Test
    void testGetAllTherapies() {
        TherapyResponse therapyResponse = TherapyResponse.builder()
                .uuid(therapyId)
                .name("Acupuncture")
                .duration(45)
                .price(BigDecimal.valueOf(1200.00))
                .active(true)
                .build();

        org.springframework.data.domain.Page<TherapyResponse> pageData = new org.springframework.data.domain.PageImpl<>(
                List.of(therapyResponse),
                org.springframework.data.domain.PageRequest.of(0, 10),
                1L
        );

        Mockito.when(therapyCustomRepository.getTherapyList(anyString(), Mockito.anyInt(), Mockito.anyInt()))
                .thenReturn(Mono.just(pageData));

        StepVerifier.create(therapyService.getAllTherapies("Acupuncture", 0, 10))
                .assertNext(response -> {
                    assertNotNull(response);
                    assertNotNull(response.getResult());
                    List<TherapyResponse> list = (List<TherapyResponse>) response.getResult();
                    assertEquals(1, list.size());
                    assertEquals("Acupuncture", list.get(0).getName());
                    assertTrue(list.get(0).getActive());
                })
                .verifyComplete();
    }

    @Test
    void testGetTherapyById_Success() {
        Mockito.when(therapyRepository.findById(therapyId))
                .thenReturn(Mono.just(therapyEntity));

        StepVerifier.create(therapyService.getTherapyById(therapyId))
                .assertNext(response -> {
                    assertNotNull(response);
                    TherapyResponse resp = (TherapyResponse) response.getResult();
                    assertEquals("Acupuncture", resp.getName());
                    assertTrue(resp.getActive());
                })
                .verifyComplete();
    }

    @Test
    void testCreateTherapy_Success() {
        Mockito.when(therapyRepository.existsByNameIgnoreCaseAndIsDeleteFalse("Acupuncture"))
                .thenReturn(Mono.just(false));

        Mockito.when(therapyRepository.save(any(TherapyEntity.class)))
                .thenReturn(Mono.just(therapyEntity));

        CreateTherapyRequest request = CreateTherapyRequest.builder()
                .name("Acupuncture")
                .duration(45)
                .price(BigDecimal.valueOf(1200.00))
                .active(true)
                .build();

        StepVerifier.create(therapyService.createTherapy(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testUpdateTherapy_Success() {
        Mockito.when(therapyRepository.findById(therapyId))
                .thenReturn(Mono.just(therapyEntity));

        Mockito.when(therapyRepository.existsByNameIgnoreCaseAndUuidNotAndIsDeleteFalse("Acupuncture Updated", therapyId))
                .thenReturn(Mono.just(false));

        Mockito.when(therapyRepository.save(any(TherapyEntity.class)))
                .thenReturn(Mono.just(therapyEntity));

        UpdateTherapyRequest request = UpdateTherapyRequest.builder()
                .uuid(therapyId)
                .name("Acupuncture Updated")
                .duration(60)
                .price(BigDecimal.valueOf(1500.00))
                .active(false)
                .build();

        StepVerifier.create(therapyService.updateTherapy(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testDeleteTherapy_Success() {
        Mockito.when(therapyRepository.findById(therapyId))
                .thenReturn(Mono.just(therapyEntity));

        Mockito.when(therapyRepository.save(any(TherapyEntity.class)))
                .thenReturn(Mono.just(therapyEntity));

        StepVerifier.create(therapyService.deleteTherapy(therapyId))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }
}
