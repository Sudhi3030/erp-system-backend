package com.erp.system.service.impl;

import com.erp.system.exception.DuplicateResourceException;
import com.erp.system.payload.request.CreateMedicinePurchaseRequest;
import com.erp.system.payload.request.MedicinePurchaseItemRequest;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.persistence.entity.MedicineBatchEntity;
import com.erp.system.persistence.entity.MedicineEntity;
import com.erp.system.persistence.entity.MedicinePurchaseEntity;
import com.erp.system.persistence.entity.MedicinePurchaseItemEntity;
import com.erp.system.persistence.entity.MedicineStockMovementEntity;
import com.erp.system.persistence.repository.*;
import com.erp.system.service.medicine.impl.MedicinePurchaseServiceImpl;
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
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith(MockitoExtension.class)
class MedicinePurchaseServiceImplTest {

    @Mock
    private MedicinePurchaseRepository purchaseRepository;

    @Mock
    private MedicinePurchaseItemRepository purchaseItemRepository;

    @Mock
    private MedicineRepository medicineRepository;

    @Mock
    private MedicineBatchRepository batchRepository;

    @Mock
    private MedicineStockMovementRepository movementRepository;

    @Mock
    private com.erp.system.persistence.custom.repository.MedicineCustomRepository medicineCustomRepository;

    @InjectMocks
    private MedicinePurchaseServiceImpl purchaseService;

    private UUID medicineId;

    @BeforeEach
    void setUp() {
        medicineId = UUID.randomUUID();
    }

    @Test
    void testCreatePurchase_Success() {
        MedicinePurchaseItemRequest item = MedicinePurchaseItemRequest.builder()
                .medicineId(medicineId)
                .batchNumber("BATCH-101")
                .expiryDate(LocalDate.now().plusYears(1))
                .manufacturingDate(LocalDate.now().minusMonths(1))
                .quantity(100)
                .purchasePrice(BigDecimal.valueOf(10))
                .sellingPrice(BigDecimal.valueOf(15))
                .build();

        CreateMedicinePurchaseRequest request = CreateMedicinePurchaseRequest.builder()
                .supplierName("Apex Pharma")
                .invoiceNumber("INV-PUR-001")
                .purchaseDate(LocalDate.now())
                .items(List.of(item))
                .build();

        MedicinePurchaseEntity savedPurchase = new MedicinePurchaseEntity();
        savedPurchase.setUuid(UUID.randomUUID());
        savedPurchase.setInvoiceNumber("INV-PUR-001");

        MedicineBatchEntity savedBatch = new MedicineBatchEntity();
        savedBatch.setUuid(UUID.randomUUID());
        savedBatch.setAvailableQuantity(100);

        Mockito.when(purchaseRepository.existsByInvoiceNumberIgnoreCaseAndIsDeleteFalse("INV-PUR-001"))
                .thenReturn(Mono.just(false));
        Mockito.when(purchaseRepository.save(any(MedicinePurchaseEntity.class)))
                .thenReturn(Mono.just(savedPurchase));
        Mockito.when(purchaseItemRepository.save(any(MedicinePurchaseItemEntity.class)))
                .thenReturn(Mono.just(new MedicinePurchaseItemEntity()));
        Mockito.when(batchRepository.findByMedicineIdAndBatchNumberIgnoreCaseAndIsDeleteFalse(eq(medicineId), eq("BATCH-101")))
                .thenReturn(Mono.empty());
        Mockito.when(batchRepository.save(any(MedicineBatchEntity.class)))
                .thenReturn(Mono.just(savedBatch));
        Mockito.when(movementRepository.save(any(MedicineStockMovementEntity.class)))
                .thenReturn(Mono.just(new MedicineStockMovementEntity()));
        Mockito.when(medicineRepository.findByUuidAndIsDeleteFalse(medicineId))
                .thenReturn(Mono.just(new MedicineEntity()));
        Mockito.when(medicineRepository.save(any(MedicineEntity.class)))
                .thenReturn(Mono.just(new MedicineEntity()));

        StepVerifier.create(purchaseService.createPurchase(request))
                .expectNextMatches(ApiResponse::getStatus)
                .verifyComplete();
    }

    @Test
    void testCreatePurchase_DuplicateInvoice() {
        CreateMedicinePurchaseRequest request = CreateMedicinePurchaseRequest.builder()
                .invoiceNumber("INV-PUR-001")
                .items(List.of())
                .build();

        Mockito.when(purchaseRepository.existsByInvoiceNumberIgnoreCaseAndIsDeleteFalse("INV-PUR-001"))
                .thenReturn(Mono.just(true));

        StepVerifier.create(purchaseService.createPurchase(request))
                .expectError(DuplicateResourceException.class)
                .verify();
    }
}

