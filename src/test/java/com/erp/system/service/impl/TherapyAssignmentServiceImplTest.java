package com.erp.system.service.impl;

import com.erp.system.payload.request.CreateTherapyAssignmentRequest;
import com.erp.system.payload.response.TherapyAssignmentResponse;
import com.erp.system.payload.response.TherapySessionResponse;
import com.erp.system.persistence.entity.*;
import com.erp.system.persistence.repository.*;
import com.erp.system.service.therapy.TherapyAssignmentService;
import com.erp.system.service.therapy.TherapySessionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;

@SpringBootTest
class TherapyAssignmentServiceImplTest {

    @Autowired
    private TherapyAssignmentService therapyAssignmentService;

    @Autowired
    private TherapySessionService therapySessionService;

    @MockBean
    private TherapyAssignmentRepository therapyAssignmentRepository;

    @MockBean
    private com.erp.system.persistence.custom.repository.TherapyAssignmentCustomRepository therapyAssignmentCustomRepository;

    @MockBean
    private TherapySessionRepository therapySessionRepository;

    @MockBean
    private PatientRepository patientRepository;

    @MockBean
    private TherapyRepository therapyRepository;

    @MockBean
    private PackageRepository packageRepository;

    @MockBean
    private PackageTherapyRepository packageTherapyRepository;

    @MockBean
    private InvoiceRepository invoiceRepository;

    @MockBean
    private PaymentRepository paymentRepository;

    private TherapyAssignmentEntity assignmentEntity;
    private TherapySessionEntity sessionEntity;
    private PatientEntity patientEntity;
    private TherapyEntity therapyEntity;
    private PackageEntity packageEntity;
    private PackageTherapyEntity packageTherapyEntity;

    private UUID assignmentId;
    private UUID sessionId;
    private UUID patientId;
    private UUID therapyId;
    private UUID packageId;

    @BeforeEach
    void setUp() {
        assignmentId = UUID.randomUUID();
        sessionId = UUID.randomUUID();
        patientId = UUID.randomUUID();
        therapyId = UUID.randomUUID();
        packageId = UUID.randomUUID();

        assignmentEntity = new TherapyAssignmentEntity();
        assignmentEntity.setUuid(assignmentId);
        assignmentEntity.setPatientId(patientId);
        assignmentEntity.setAssignmentType("Standalone");
        assignmentEntity.setTherapyId(therapyId);
        assignmentEntity.setAssignedDate(LocalDate.now());
        assignmentEntity.setStatus("Active");
        assignmentEntity.setActive(true);
        assignmentEntity.setIsDelete(false);

        sessionEntity = new TherapySessionEntity();
        sessionEntity.setUuid(sessionId);
        sessionEntity.setPatientId(patientId);
        sessionEntity.setTherapyAssignmentId(assignmentId);
        sessionEntity.setTherapyId(therapyId);
        sessionEntity.setSessionNumber(1);
        sessionEntity.setSessionDate(LocalDate.now());
        sessionEntity.setStatus("Pending");
        sessionEntity.setActive(true);
        sessionEntity.setIsDelete(false);

        patientEntity = new PatientEntity();
        patientEntity.setUuid(patientId);
        patientEntity.setName("David Miller");
        patientEntity.setIsDelete(false);

        therapyEntity = new TherapyEntity();
        therapyEntity.setUuid(therapyId);
        therapyEntity.setName("Acupuncture");
        therapyEntity.setIsDelete(false);

        packageEntity = new PackageEntity();
        packageEntity.setUuid(packageId);
        packageEntity.setPackageName("Wellness Package");
        packageEntity.setIsDelete(false);

        packageTherapyEntity = new PackageTherapyEntity();
        packageTherapyEntity.setUuid(UUID.randomUUID());
        packageTherapyEntity.setPackageId(packageId);
        packageTherapyEntity.setTherapyId(therapyId);
        packageTherapyEntity.setQuantity(3);
        packageTherapyEntity.setIsDelete(false);

        Mockito.when(invoiceRepository.save(any(InvoiceEntity.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        Mockito.when(paymentRepository.save(any(PaymentEntity.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));
    }

    @Test
    void testAssignStandaloneTherapy_Success() {
        Mockito.when(patientRepository.findById(patientId))
                .thenReturn(Mono.just(patientEntity));

        Mockito.when(therapyRepository.findById(therapyId))
                .thenReturn(Mono.just(therapyEntity));

        Mockito.when(therapyAssignmentRepository.save(any(TherapyAssignmentEntity.class)))
                .thenReturn(Mono.just(assignmentEntity));

        Mockito.when(therapySessionRepository.save(any(TherapySessionEntity.class)))
                .thenReturn(Mono.just(sessionEntity));

        CreateTherapyAssignmentRequest request = CreateTherapyAssignmentRequest.builder()
                .patientId(patientId)
                .assignmentType("Standalone")
                .therapyId(therapyId)
                .assignedDate(LocalDate.now())
                .build();

        StepVerifier.create(therapyAssignmentService.assignTherapyOrPackage(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();

        Mockito.verify(therapySessionRepository, Mockito.times(1)).save(any(TherapySessionEntity.class));
    }

    @Test
    void testAssignPackage_Success() {
        assignmentEntity.setAssignmentType("Package");
        assignmentEntity.setTherapyId(null);
        assignmentEntity.setPackageId(packageId);

        Mockito.when(patientRepository.findById(patientId))
                .thenReturn(Mono.just(patientEntity));

        Mockito.when(packageRepository.findById(packageId))
                .thenReturn(Mono.just(packageEntity));

        Mockito.when(therapyAssignmentRepository.save(any(TherapyAssignmentEntity.class)))
                .thenReturn(Mono.just(assignmentEntity));

        Mockito.when(packageTherapyRepository.findAllByPackageIdAndIsDeleteFalse(packageId))
                .thenReturn(Flux.just(packageTherapyEntity));

        Mockito.when(therapySessionRepository.saveAll(any(Iterable.class)))
                .thenReturn(Flux.just(sessionEntity));

        CreateTherapyAssignmentRequest request = CreateTherapyAssignmentRequest.builder()
                .patientId(patientId)
                .assignmentType("Package")
                .packageId(packageId)
                .assignedDate(LocalDate.now())
                .build();

        StepVerifier.create(therapyAssignmentService.assignTherapyOrPackage(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();

        Mockito.verify(therapySessionRepository, Mockito.times(1)).saveAll(any(Iterable.class));
    }

    @Test
    void testGetAllAssignments() {
        TherapyAssignmentResponse assignmentResponse = TherapyAssignmentResponse.builder()
                .uuid(assignmentId)
                .patientId(patientId)
                .patientName("David Miller")
                .assignmentType("Standalone")
                .therapyId(therapyId)
                .therapyName("Acupuncture")
                .assignedDate(LocalDate.now())
                .status("Active")
                .active(true)
                .build();

        org.springframework.data.domain.Page<TherapyAssignmentResponse> pageData = new org.springframework.data.domain.PageImpl<>(
                List.of(assignmentResponse),
                org.springframework.data.domain.PageRequest.of(0, 10),
                1L
        );

        Mockito.when(therapyAssignmentCustomRepository.getAssignmentList(any(UUID.class), anyString(), anyInt(), anyInt()))
                .thenReturn(Mono.just(pageData));

        StepVerifier.create(therapyAssignmentService.getAllAssignments(patientId, "Standalone", 0, 10))
                .assertNext(response -> {
                    assertNotNull(response);
                    List<TherapyAssignmentResponse> list = (List<TherapyAssignmentResponse>) response.getResult();
                    assertEquals(1, list.size());
                    assertEquals("Standalone", list.get(0).getAssignmentType());
                    assertEquals("David Miller", list.get(0).getPatientName());
                })
                .verifyComplete();
    }

    @Test
    void testGetAssignmentById_Success() {
        Mockito.when(therapyAssignmentRepository.findById(assignmentId))
                .thenReturn(Mono.just(assignmentEntity));

        Mockito.when(patientRepository.findById(patientId))
                .thenReturn(Mono.just(patientEntity));

        Mockito.when(therapyRepository.findById(therapyId))
                .thenReturn(Mono.just(therapyEntity));

        StepVerifier.create(therapyAssignmentService.getAssignmentById(assignmentId))
                .assertNext(response -> {
                    assertNotNull(response);
                    TherapyAssignmentResponse resp = (TherapyAssignmentResponse) response.getResult();
                    assertEquals("Standalone", resp.getAssignmentType());
                    assertEquals("David Miller", resp.getPatientName());
                })
                .verifyComplete();
    }

    @Test
    void testDeleteAssignment_Success() {
        Mockito.when(therapyAssignmentRepository.findById(assignmentId))
                .thenReturn(Mono.just(assignmentEntity));

        Mockito.when(therapyAssignmentRepository.save(any(TherapyAssignmentEntity.class)))
                .thenReturn(Mono.just(assignmentEntity));

        Mockito.when(therapySessionRepository.findAllByTherapyAssignmentIdAndIsDeleteFalse(assignmentId))
                .thenReturn(Flux.just(sessionEntity));

        Mockito.when(therapySessionRepository.save(any(TherapySessionEntity.class)))
                .thenReturn(Mono.just(sessionEntity));

        StepVerifier.create(therapyAssignmentService.deleteAssignment(assignmentId))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testGetAllSessions() {
        Mockito.when(therapySessionRepository.findAllBySearchAndPagination(any(UUID.class), any(UUID.class), anyString(), any(), anyInt(), anyLong()))
                .thenReturn(Flux.just(sessionEntity));

        Mockito.when(patientRepository.findById(patientId))
                .thenReturn(Mono.just(patientEntity));

        Mockito.when(therapyRepository.findById(therapyId))
                .thenReturn(Mono.just(therapyEntity));

        Mockito.when(therapySessionRepository.countBySearch(any(UUID.class), any(UUID.class), anyString(), any()))
                .thenReturn(Mono.just(1L));

        StepVerifier.create(therapySessionService.getAllSessions(patientId, assignmentId, "Pending", 0, 10))
                .assertNext(response -> {
                    assertNotNull(response);
                    List<TherapySessionResponse> list = (List<TherapySessionResponse>) response.getResult();
                    assertEquals(1, list.size());
                    assertEquals(1, list.get(0).getSessionNumber());
                    assertEquals("David Miller", list.get(0).getPatientName());
                })
                .verifyComplete();
    }

    @Test
    void testUpdateSessionStatus_Success() {
        Mockito.when(therapySessionRepository.findById(sessionId))
                .thenReturn(Mono.just(sessionEntity));

        Mockito.when(therapySessionRepository.save(any(TherapySessionEntity.class)))
                .thenReturn(Mono.just(sessionEntity));

        StepVerifier.create(therapySessionService.updateSessionStatus(sessionId, "Completed", "Done successfully", LocalDate.now()))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }
}
