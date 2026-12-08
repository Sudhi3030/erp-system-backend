package com.erp.system.service.impl;

import com.erp.system.exception.BadRequestException;
import com.erp.system.payload.request.CreateMedicineIssueRequest;
import com.erp.system.payload.request.MedicineIssueItemRequest;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.persistence.entity.*;
import com.erp.system.persistence.repository.*;
import com.erp.system.service.medicine.impl.MedicineIssueServiceImpl;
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
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith(MockitoExtension.class)
class MedicineIssueServiceImplTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private MedicineRepository medicineRepository;

    @Mock
    private MedicineBatchRepository batchRepository;

    @Mock
    private PatientMedicineIssueRepository issueRepository;

    @Mock
    private PatientMedicineIssueItemRepository issueItemRepository;

    @Mock
    private MedicineStockMovementRepository movementRepository;

    @Mock
    private InvoiceRepository invoiceRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private com.erp.system.persistence.custom.repository.MedicineCustomRepository medicineCustomRepository;

    @InjectMocks
    private MedicineIssueServiceImpl issueService;

    private UUID patientId;
    private UUID medicineId;
    private UUID batchId;
    private PatientEntity patientEntity;
    private MedicineBatchEntity batchEntity;

    @BeforeEach
    void setUp() {
        patientId = UUID.randomUUID();
        medicineId = UUID.randomUUID();
        batchId = UUID.randomUUID();

        patientEntity = new PatientEntity();
        patientEntity.setUuid(patientId);
        patientEntity.setName("John Doe");

        batchEntity = new MedicineBatchEntity();
        batchEntity.setUuid(batchId);
        batchEntity.setMedicineId(medicineId);
        batchEntity.setBatchNumber("BATCH-101");
        batchEntity.setAvailableQuantity(50);
        batchEntity.setPurchasePrice(BigDecimal.valueOf(10.00));
        batchEntity.setSellingPrice(BigDecimal.valueOf(15.00));
        batchEntity.setExpiryDate(LocalDate.now().plusMonths(6));
    }

    @Test
    void testIssueMedicine_ExplicitBatch_Success() {
        MedicineIssueItemRequest item = MedicineIssueItemRequest.builder()
                .medicineId(medicineId)
                .batchId(batchId)
                .quantity(5)
                .unitPrice(BigDecimal.valueOf(15.00))
                .build();

        CreateMedicineIssueRequest request = CreateMedicineIssueRequest.builder()
                .patientId(patientId)
                .items(List.of(item))
                .createInvoice(true)
                .paidAmount(BigDecimal.valueOf(75.00))
                .paymentMethod("CASH")
                .build();

        PatientMedicineIssueEntity savedIssue = new PatientMedicineIssueEntity();
        savedIssue.setUuid(UUID.randomUUID());
        savedIssue.setIssueNumber("ISS-20261105-1234");
        savedIssue.setIssueDate(LocalDate.now());

        InvoiceEntity savedInvoice = InvoiceEntity.builder()
                .uuid(UUID.randomUUID())
                .invoiceNumber("INV-MED-ISS-20261105-1234")
                .build();

        Mockito.when(patientRepository.findById(patientId)).thenReturn(Mono.just(patientEntity));
        Mockito.when(batchRepository.findByUuidAndIsDeleteFalse(batchId)).thenReturn(Mono.just(batchEntity));
        Mockito.when(issueRepository.save(any(PatientMedicineIssueEntity.class))).thenReturn(Mono.just(savedIssue));
        Mockito.when(batchRepository.deductStock(eq(batchId), eq(5))).thenReturn(Mono.just(1));
        Mockito.when(issueItemRepository.save(any(PatientMedicineIssueItemEntity.class))).thenReturn(Mono.just(new PatientMedicineIssueItemEntity()));
        Mockito.when(movementRepository.save(any(MedicineStockMovementEntity.class))).thenReturn(Mono.just(new MedicineStockMovementEntity()));
        Mockito.when(invoiceRepository.save(any(InvoiceEntity.class))).thenReturn(Mono.just(savedInvoice));
        Mockito.when(paymentRepository.save(any(PaymentEntity.class))).thenReturn(Mono.just(new PaymentEntity()));

        StepVerifier.create(issueService.issueMedicine(request))
                .expectNextMatches(ApiResponse::getStatus)
                .verifyComplete();
    }

    @Test
    void testIssueMedicine_ExpiredBatch_Fails() {
        batchEntity.setExpiryDate(LocalDate.now().minusDays(1)); // Expired

        MedicineIssueItemRequest item = MedicineIssueItemRequest.builder()
                .medicineId(medicineId)
                .batchId(batchId)
                .quantity(5)
                .build();

        CreateMedicineIssueRequest request = CreateMedicineIssueRequest.builder()
                .patientId(patientId)
                .items(List.of(item))
                .build();

        Mockito.when(patientRepository.findById(patientId)).thenReturn(Mono.just(patientEntity));
        Mockito.when(batchRepository.findByUuidAndIsDeleteFalse(batchId)).thenReturn(Mono.just(batchEntity));

        StepVerifier.create(issueService.issueMedicine(request))
                .expectError(BadRequestException.class)
                .verify();
    }

    @Test
    void testIssueMedicine_FIFOAllocation_Success() {
        MedicineBatchEntity batch1 = new MedicineBatchEntity();
        batch1.setUuid(UUID.randomUUID());
        batch1.setAvailableQuantity(3);
        batch1.setExpiryDate(LocalDate.now().plusMonths(2));
        batch1.setPurchasePrice(BigDecimal.valueOf(10));
        batch1.setSellingPrice(BigDecimal.valueOf(15));

        MedicineBatchEntity batch2 = new MedicineBatchEntity();
        batch2.setUuid(UUID.randomUUID());
        batch2.setAvailableQuantity(10);
        batch2.setExpiryDate(LocalDate.now().plusMonths(5));
        batch2.setPurchasePrice(BigDecimal.valueOf(12));
        batch2.setSellingPrice(BigDecimal.valueOf(15));

        MedicineIssueItemRequest item = MedicineIssueItemRequest.builder()
                .medicineId(medicineId)
                .quantity(7) // Requires 3 from batch1 + 4 from batch2
                .build();

        CreateMedicineIssueRequest request = CreateMedicineIssueRequest.builder()
                .patientId(patientId)
                .items(List.of(item))
                .createInvoice(false)
                .build();

        PatientMedicineIssueEntity savedIssue = new PatientMedicineIssueEntity();
        savedIssue.setUuid(UUID.randomUUID());
        savedIssue.setIssueNumber("ISS-FIFO-001");
        savedIssue.setIssueDate(LocalDate.now());

        Mockito.when(patientRepository.findById(patientId)).thenReturn(Mono.just(patientEntity));
        Mockito.when(batchRepository.findByMedicineIdAndActiveTrueAndIsDeleteFalseAndAvailableQuantityGreaterThanOrderByExpiryDateAsc(eq(medicineId), eq(0)))
                .thenReturn(Flux.just(batch1, batch2));
        Mockito.when(issueRepository.save(any(PatientMedicineIssueEntity.class))).thenReturn(Mono.just(savedIssue));
        Mockito.when(batchRepository.deductStock(any(UUID.class), any(Integer.class))).thenReturn(Mono.just(1));
        Mockito.when(batchRepository.findByUuidAndIsDeleteFalse(any(UUID.class))).thenReturn(Mono.just(batch1));
        Mockito.when(issueItemRepository.save(any(PatientMedicineIssueItemEntity.class))).thenReturn(Mono.just(new PatientMedicineIssueItemEntity()));
        Mockito.when(movementRepository.save(any(MedicineStockMovementEntity.class))).thenReturn(Mono.just(new MedicineStockMovementEntity()));

        StepVerifier.create(issueService.issueMedicine(request))
                .expectNextMatches(ApiResponse::getStatus)
                .verifyComplete();
    }

    @Test
    void testIssueMedicine_ReducesMedicineTotalQuantityAndBatchStock() {
        MedicineEntity med = new MedicineEntity();
        med.setUuid(medicineId);
        med.setMedicineName("Triphala Syrup");
        med.setPurchasePrice(BigDecimal.valueOf(120.00));
        med.setSellingPrice(BigDecimal.valueOf(120.00));
        med.setTotalStock(30);
        med.setStock(30);

        MedicineBatchEntity autoBatch = new MedicineBatchEntity();
        autoBatch.setUuid(batchId);
        autoBatch.setMedicineId(medicineId);
        autoBatch.setAvailableQuantity(30);
        autoBatch.setPurchasePrice(BigDecimal.valueOf(120.00));
        autoBatch.setSellingPrice(BigDecimal.valueOf(120.00));
        autoBatch.setExpiryDate(LocalDate.now().plusYears(2));

        MedicineIssueItemRequest item = MedicineIssueItemRequest.builder()
                .medicineId(medicineId)
                .quantity(6)
                .build();

        CreateMedicineIssueRequest request = CreateMedicineIssueRequest.builder()
                .patientId(patientId)
                .items(List.of(item))
                .createInvoice(false)
                .build();

        PatientMedicineIssueEntity savedIssue = new PatientMedicineIssueEntity();
        savedIssue.setUuid(UUID.randomUUID());
        savedIssue.setIssueNumber("ISS-SELL-001");
        savedIssue.setIssueDate(LocalDate.now());

        Mockito.when(patientRepository.findById(patientId)).thenReturn(Mono.just(patientEntity));
        Mockito.when(batchRepository.findByMedicineIdAndActiveTrueAndIsDeleteFalseAndAvailableQuantityGreaterThanOrderByExpiryDateAsc(eq(medicineId), eq(0)))
                .thenReturn(Flux.empty());
        Mockito.when(medicineRepository.findByUuidAndIsDeleteFalse(medicineId)).thenReturn(Mono.just(med));
        Mockito.when(batchRepository.save(any(MedicineBatchEntity.class))).thenReturn(Mono.just(autoBatch));
        Mockito.when(issueRepository.save(any(PatientMedicineIssueEntity.class))).thenReturn(Mono.just(savedIssue));
        Mockito.when(batchRepository.deductStock(eq(batchId), eq(6))).thenReturn(Mono.just(1));
        Mockito.when(batchRepository.findByUuidAndIsDeleteFalse(batchId)).thenReturn(Mono.just(autoBatch));
        Mockito.when(issueItemRepository.save(any(PatientMedicineIssueItemEntity.class))).thenReturn(Mono.just(new PatientMedicineIssueItemEntity()));
        Mockito.when(movementRepository.save(any(MedicineStockMovementEntity.class))).thenReturn(Mono.just(new MedicineStockMovementEntity()));
        Mockito.when(medicineRepository.deductMedicineStock(eq(medicineId), eq(6))).thenReturn(Mono.just(1));

        StepVerifier.create(issueService.issueMedicine(request))
                .expectNextMatches(ApiResponse::getStatus)
                .verifyComplete();

        Mockito.verify(batchRepository, Mockito.times(1)).deductStock(eq(batchId), eq(6));
        Mockito.verify(medicineRepository, Mockito.times(1)).deductMedicineStock(eq(medicineId), eq(6));
    }
}

