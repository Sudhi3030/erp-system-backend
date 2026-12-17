package com.erp.system.service.impl;

import com.erp.system.exception.DuplicateResourceException;
import com.erp.system.payload.request.CreateMedicineRequest;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.MedicineResponse;
import com.erp.system.persistence.custom.repository.MedicineCustomRepository;
import com.erp.system.persistence.entity.MedicineEntity;
import com.erp.system.persistence.repository.MedicineBatchRepository;
import com.erp.system.persistence.repository.MedicinePurchaseItemRepository;
import com.erp.system.persistence.repository.MedicineRepository;
import com.erp.system.persistence.repository.PatientMedicineIssueItemRepository;
import com.erp.system.service.medicine.impl.MedicineServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class MedicineServiceImplTest {

    @Mock
    private MedicineRepository medicineRepository;

    @Mock
    private MedicineCustomRepository medicineCustomRepository;

    @Mock
    private MedicineBatchRepository medicineBatchRepository;

    @Mock
    private MedicinePurchaseItemRepository purchaseItemRepository;

    @Mock
    private PatientMedicineIssueItemRepository issueItemRepository;

    @InjectMocks
    private MedicineServiceImpl medicineService;

    private UUID medicineId;
    private MedicineEntity medicineEntity;

    @BeforeEach
    void setUp() {
        medicineId = UUID.randomUUID();
        medicineEntity = new MedicineEntity();
        medicineEntity.setUuid(medicineId);
        medicineEntity.setMedicineName("Ashwagandha 500mg");
        medicineEntity.setGenericName("Withania somnifera");
        medicineEntity.setCategory("Ayurveda");
        medicineEntity.setUnit("Tablet");
        medicineEntity.setPurchasePrice(BigDecimal.valueOf(10.00));
        medicineEntity.setSellingPrice(BigDecimal.valueOf(15.00));
        medicineEntity.setMinimumStockLevel(20);
        medicineEntity.setActive(true);
        medicineEntity.setIsDelete(false);
    }

    @Test
    void testCreateMedicine_Success() {
        CreateMedicineRequest request = CreateMedicineRequest.builder()
                .medicineName("Ashwagandha 500mg")
                .genericName("Withania somnifera")
                .category("Ayurveda")
                .unit("Tablet")
                .purchasePrice(BigDecimal.valueOf(10.00))
                .sellingPrice(BigDecimal.valueOf(15.00))
                .minimumStockLevel(20)
                .build();

        Mockito.when(medicineRepository.existsByMedicineNameIgnoreCaseAndIsDeleteFalse("Ashwagandha 500mg"))
                .thenReturn(Mono.just(false));
        Mockito.when(medicineRepository.save(any(MedicineEntity.class)))
                .thenReturn(Mono.just(medicineEntity));

        StepVerifier.create(medicineService.createMedicine(request))
                .expectNextMatches(ApiResponse::getStatus)
                .verifyComplete();
    }

    @Test
    void testCreateMedicine_DuplicateName() {
        CreateMedicineRequest request = CreateMedicineRequest.builder()
                .medicineName("Ashwagandha 500mg")
                .unit("Tablet")
                .build();

        Mockito.when(medicineRepository.existsByMedicineNameIgnoreCaseAndIsDeleteFalse("Ashwagandha 500mg"))
                .thenReturn(Mono.just(true));

        StepVerifier.create(medicineService.createMedicine(request))
                .expectError(DuplicateResourceException.class)
                .verify();
    }

    @Test
    void testGetMedicineById_Success() {
        MedicineResponse response = MedicineResponse.builder()
                .uuid(medicineId)
                .medicineName("Ashwagandha 500mg")
                .availableStock(50)
                .build();

        Mockito.when(medicineCustomRepository.getMedicineByIdWithStock(medicineId))
                .thenReturn(Mono.just(response));

        StepVerifier.create(medicineService.getMedicineById(medicineId))
                .expectNextMatches(resp -> resp.getResult() != null)
                .verifyComplete();
    }

    @Test
    void testDeleteMedicine_WithTransactions_DeactivatesInstead() {
        Mockito.when(medicineRepository.findByUuidAndIsDeleteFalse(medicineId))
                .thenReturn(Mono.just(medicineEntity));
        Mockito.when(medicineBatchRepository.existsByMedicineIdAndIsDeleteFalse(medicineId))
                .thenReturn(Mono.just(true));
        Mockito.when(purchaseItemRepository.existsByMedicineIdAndIsDeleteFalse(medicineId))
                .thenReturn(Mono.just(false));
        Mockito.when(issueItemRepository.existsByMedicineIdAndIsDeleteFalse(medicineId))
                .thenReturn(Mono.just(false));
        Mockito.when(medicineRepository.save(any(MedicineEntity.class)))
                .thenReturn(Mono.just(medicineEntity));

        StepVerifier.create(medicineService.deleteMedicine(medicineId))
                .expectNextMatches(resp -> resp.getStatus() && resp.getMessage().contains("deactivated"))
                .verifyComplete();

        assertFalse(medicineEntity.getActive());
    }

    @Test
    void testCreateMedicine_FiveFieldsOnly_SetsTotalQuantityAndDefaultsSellingPrice() {
        CreateMedicineRequest request = CreateMedicineRequest.builder()
                .medicineName("Triphala Syrup")
                .unit("Bottle")
                .purchasePrice(BigDecimal.valueOf(120.00))
                .totalQuantity(50)
                .minimumStockLevel(10)
                .build();

        Mockito.when(medicineRepository.existsByMedicineNameIgnoreCaseAndIsDeleteFalse("Triphala Syrup"))
                .thenReturn(Mono.just(false));
        Mockito.when(medicineRepository.save(any(MedicineEntity.class)))
                .thenAnswer(invocation -> {
                    MedicineEntity arg = invocation.getArgument(0);
                    arg.setUuid(medicineId);
                    assertEquals(50, arg.getStock());
                    assertEquals(50, arg.getTotalStock());
                    assertEquals(BigDecimal.valueOf(120.00), arg.getPurchasePrice());
                    assertEquals(BigDecimal.valueOf(120.00), arg.getSellingPrice());
                    assertEquals(10, arg.getMinimumStockLevel());
                    return Mono.just(arg);
                });
        Mockito.when(medicineBatchRepository.save(any()))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(medicineService.createMedicine(request))
                .expectNextMatches(ApiResponse::getStatus)
                .verifyComplete();

        Mockito.verify(medicineBatchRepository, Mockito.times(1)).save(any());
    }

    @Test
    void testCreateMedicine_WithMaxStockMinStockPrice_SetsInitialStockFromMaxStock() {
        CreateMedicineRequest request = CreateMedicineRequest.builder()
                .medicineName("Acidity Tablet")
                .maxStock(100)
                .minStock(10)
                .price(BigDecimal.valueOf(155.00))
                .unit("Tablet")
                .build();

        Mockito.when(medicineRepository.existsByMedicineNameIgnoreCaseAndIsDeleteFalse("Acidity Tablet"))
                .thenReturn(Mono.just(false));
        Mockito.when(medicineRepository.save(any(MedicineEntity.class)))
                .thenAnswer(invocation -> {
                    MedicineEntity arg = invocation.getArgument(0);
                    arg.setUuid(medicineId);
                    assertEquals(100, arg.getMaxStock());
                    assertEquals(100, arg.getStock());
                    assertEquals(100, arg.getTotalStock());
                    assertEquals(10, arg.getMinimumStockLevel());
                    assertEquals(BigDecimal.valueOf(155.00), arg.getPurchasePrice());
                    assertEquals(BigDecimal.valueOf(155.00), arg.getSellingPrice());
                    return Mono.just(arg);
                });
        Mockito.when(medicineBatchRepository.save(any()))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(medicineService.createMedicine(request))
                .expectNextMatches(ApiResponse::getStatus)
                .verifyComplete();

        Mockito.verify(medicineBatchRepository, Mockito.times(1)).save(any());
    }
}
