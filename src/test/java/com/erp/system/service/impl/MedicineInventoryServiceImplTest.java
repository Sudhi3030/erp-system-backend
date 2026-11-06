package com.erp.system.service.impl;

import com.erp.system.exception.BadRequestException;
import com.erp.system.payload.request.StockAdjustmentRequest;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.persistence.custom.repository.MedicineCustomRepository;
import com.erp.system.persistence.entity.MedicineBatchEntity;
import com.erp.system.persistence.entity.MedicineStockMovementEntity;
import com.erp.system.persistence.repository.MedicineBatchRepository;
import com.erp.system.persistence.repository.MedicineRepository;
import com.erp.system.persistence.repository.MedicineStockMovementRepository;
import com.erp.system.service.medicine.impl.MedicineInventoryServiceImpl;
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
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith(MockitoExtension.class)
class MedicineInventoryServiceImplTest {

    @Mock
    private MedicineCustomRepository medicineCustomRepository;

    @Mock
    private MedicineBatchRepository medicineBatchRepository;

    @Mock
    private MedicineRepository medicineRepository;

    @Mock
    private MedicineStockMovementRepository movementRepository;

    @InjectMocks
    private MedicineInventoryServiceImpl inventoryService;

    private UUID batchId;
    private MedicineBatchEntity batchEntity;

    @BeforeEach
    void setUp() {
        batchId = UUID.randomUUID();
        batchEntity = new MedicineBatchEntity();
        batchEntity.setUuid(batchId);
        batchEntity.setMedicineId(UUID.randomUUID());
        batchEntity.setBatchNumber("BATCH-001");
        batchEntity.setAvailableQuantity(50);
        batchEntity.setPurchasePrice(BigDecimal.valueOf(10));
        batchEntity.setSellingPrice(BigDecimal.valueOf(15));
        batchEntity.setExpiryDate(LocalDate.now().plusMonths(6));
    }

    @Test
    void testAdjustStock_Positive_Success() {
        StockAdjustmentRequest request = StockAdjustmentRequest.builder()
                .batchId(batchId)
                .quantity(10)
                .movementType("MANUAL_ADJUSTMENT")
                .reason("Count discrepancy correction")
                .build();

        Mockito.when(medicineBatchRepository.findByUuidAndIsDeleteFalse(batchId))
                .thenReturn(Mono.just(batchEntity));
        Mockito.when(medicineBatchRepository.addStock(eq(batchId), eq(10)))
                .thenReturn(Mono.just(1));
        Mockito.when(movementRepository.save(any(MedicineStockMovementEntity.class)))
                .thenReturn(Mono.just(new MedicineStockMovementEntity()));

        StepVerifier.create(inventoryService.adjustStock(request))
                .expectNextMatches(ApiResponse::getStatus)
                .verifyComplete();
    }

    @Test
    void testAdjustStock_Negative_InsufficientStock() {
        StockAdjustmentRequest request = StockAdjustmentRequest.builder()
                .batchId(batchId)
                .quantity(-100) // greater than 50 available
                .movementType("DAMAGE")
                .reason("Broken bottles")
                .build();

        Mockito.when(medicineBatchRepository.findByUuidAndIsDeleteFalse(batchId))
                .thenReturn(Mono.just(batchEntity));

        StepVerifier.create(inventoryService.adjustStock(request))
                .expectError(BadRequestException.class)
                .verify();
    }
}

