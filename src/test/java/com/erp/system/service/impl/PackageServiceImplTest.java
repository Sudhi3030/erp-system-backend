package com.erp.system.service.impl;

import com.erp.system.payload.request.CreatePackageRequest;
import com.erp.system.payload.request.PackageTherapyDto;
import com.erp.system.payload.request.UpdatePackageRequest;
import com.erp.system.payload.response.IncludedTherapyResponseDto;
import com.erp.system.payload.response.PackageResponse;
import com.erp.system.persistence.entity.PackageEntity;
import com.erp.system.persistence.entity.PackageTherapyEntity;
import com.erp.system.persistence.repository.PackageRepository;
import com.erp.system.persistence.repository.PackageTherapyRepository;
import com.erp.system.service.packageService.PackageService;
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
class PackageServiceImplTest {

    @Autowired
    private PackageService packageService;

    @MockBean
    private PackageRepository packageRepository;

    @MockBean
    private PackageTherapyRepository packageTherapyRepository;

    @MockBean
    private com.erp.system.persistence.custom.repository.PackageCustomRepository packageCustomRepository;

    private PackageEntity packageEntity;
    private UUID packageId;
    private UUID therapyId;
    private IncludedTherapyResponseDto includedTherapyResponse;
    private PackageTherapyEntity mappingEntity;

    @BeforeEach
    void setUp() {
        packageId = UUID.randomUUID();
        therapyId = UUID.randomUUID();

        packageEntity = new PackageEntity();
        packageEntity.setUuid(packageId);
        packageEntity.setPackageName("Spine Care Therapy");
        packageEntity.setPrice(BigDecimal.valueOf(7500.00));
        packageEntity.setActive(true);
        packageEntity.setIsDelete(false);

        includedTherapyResponse = IncludedTherapyResponseDto.builder()
                .therapyId(therapyId)
                .therapyName("Acupuncture")
                .duration(45)
                .price(BigDecimal.valueOf(1200.00))
                .quantity(3)
                .build();

        mappingEntity = new PackageTherapyEntity();
        mappingEntity.setUuid(UUID.randomUUID());
        mappingEntity.setPackageId(packageId);
        mappingEntity.setTherapyId(therapyId);
        mappingEntity.setQuantity(3);
        mappingEntity.setActive(true);
        mappingEntity.setIsDelete(false);
    }

    @Test
    void testGetAllPackages() {
        PackageResponse pkgResp = PackageResponse.builder()
                .uuid(packageId)
                .packageName("Spine Care Therapy")
                .price(BigDecimal.valueOf(7500.00))
                .active(true)
                .build();

        org.springframework.data.domain.Page<PackageResponse> page =
                new org.springframework.data.domain.PageImpl<>(List.of(pkgResp), org.springframework.data.domain.PageRequest.of(0, 10), 1L);

        Mockito.when(packageCustomRepository.getPackageList(any(), Mockito.anyInt(), Mockito.anyInt()))
                .thenReturn(Mono.just(page));

        Mockito.when(packageTherapyRepository.findIncludedTherapiesByPackageId(packageId))
                .thenReturn(Flux.just(includedTherapyResponse));

        StepVerifier.create(packageService.getAllPackages("Spine", 0, 10))
                .assertNext(response -> {
                    assertNotNull(response);
                    List<PackageResponse> list = (List<PackageResponse>) response.getResult();
                    assertEquals(1, list.size());
                    assertEquals("Spine Care Therapy", list.get(0).getPackageName());
                    assertEquals(1, list.get(0).getTherapies().size());
                    assertEquals("Acupuncture", list.get(0).getTherapies().get(0).getTherapyName());
                })
                .verifyComplete();
    }

    @Test
    void testGetPackageById_Success() {
        Mockito.when(packageRepository.findById(packageId))
                .thenReturn(Mono.just(packageEntity));

        Mockito.when(packageTherapyRepository.findIncludedTherapiesByPackageId(packageId))
                .thenReturn(Flux.just(includedTherapyResponse));

        StepVerifier.create(packageService.getPackageById(packageId))
                .assertNext(response -> {
                    assertNotNull(response);
                    PackageResponse resp = (PackageResponse) response.getResult();
                    assertEquals("Spine Care Therapy", resp.getPackageName());
                    assertEquals(1, resp.getTherapies().size());
                })
                .verifyComplete();
    }

    @Test
    void testCreatePackage_Success() {
        Mockito.when(packageRepository.existsByPackageNameIgnoreCaseAndIsDeleteFalse("Spine Care Therapy"))
                .thenReturn(Mono.just(false));

        Mockito.when(packageRepository.save(any(PackageEntity.class)))
                .thenReturn(Mono.just(packageEntity));

        Mockito.when(packageTherapyRepository.saveAll(any(Iterable.class)))
                .thenReturn(Flux.just(mappingEntity));

        CreatePackageRequest request = CreatePackageRequest.builder()
                .packageName("Spine Care Therapy")
                .price(BigDecimal.valueOf(7500.00))
                .active(true)
                .therapies(List.of(new PackageTherapyDto(therapyId, 3)))
                .build();

        StepVerifier.create(packageService.createPackage(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testUpdatePackage_Success() {
        Mockito.when(packageRepository.findById(packageId))
                .thenReturn(Mono.just(packageEntity));

        Mockito.when(packageRepository.existsByPackageNameIgnoreCaseAndUuidNotAndIsDeleteFalse("Spine Care Therapy Updated", packageId))
                .thenReturn(Mono.just(false));

        Mockito.when(packageRepository.save(any(PackageEntity.class)))
                .thenReturn(Mono.just(packageEntity));

        Mockito.when(packageTherapyRepository.deleteAllByPackageId(packageId))
                .thenReturn(Mono.empty());

        Mockito.when(packageTherapyRepository.saveAll(any(Iterable.class)))
                .thenReturn(Flux.just(mappingEntity));

        UpdatePackageRequest request = UpdatePackageRequest.builder()
                .uuid(packageId)
                .packageName("Spine Care Therapy Updated")
                .price(BigDecimal.valueOf(7800.00))
                .active(false)
                .therapies(List.of(new PackageTherapyDto(therapyId, 4)))
                .build();

        StepVerifier.create(packageService.updatePackage(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testDeletePackage_Success() {
        Mockito.when(packageRepository.findById(packageId))
                .thenReturn(Mono.just(packageEntity));

        Mockito.when(packageRepository.save(any(PackageEntity.class)))
                .thenReturn(Mono.just(packageEntity));

        Mockito.when(packageTherapyRepository.findAllByPackageIdAndIsDeleteFalse(packageId))
                .thenReturn(Flux.just(mappingEntity));

        Mockito.when(packageTherapyRepository.save(any(PackageTherapyEntity.class)))
                .thenReturn(Mono.just(mappingEntity));

        StepVerifier.create(packageService.deletePackage(packageId))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }
}
