package com.erp.system.service.impl;

import com.erp.system.payload.request.CreatePatientRequest;
import com.erp.system.payload.response.FollowUpResponse;
import com.erp.system.persistence.entity.FollowUpEntity;
import com.erp.system.persistence.entity.PatientEntity;
import com.erp.system.persistence.repository.FollowUpRepository;
import com.erp.system.persistence.repository.PatientRepository;
import com.erp.system.service.followup.FollowUpService;
import com.erp.system.service.notification.NotificationService;
import com.erp.system.service.patient.PatientService;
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
import static org.mockito.ArgumentMatchers.anyString;

@SpringBootTest
class FollowUpServiceImplTest {

    @Autowired
    private FollowUpService followUpService;

    @Autowired
    private PatientService patientService;

    @MockBean
    private FollowUpRepository followUpRepository;

    @MockBean
    private PatientRepository patientRepository;

    @MockBean
    private com.erp.system.persistence.repository.UserRepository userRepository;

    @MockBean
    private com.erp.system.persistence.repository.DoctorRepository doctorRepository;

    @MockBean
    private com.erp.system.persistence.repository.ConsultationRepository consultationRepository;

    @MockBean
    private NotificationService notificationService;

    @MockBean
    private com.erp.system.persistence.custom.repository.FollowUpCustomRepository followUpCustomRepository;

    private FollowUpEntity followUpEntity;
    private FollowUpResponse followUpResponse;
    private UUID followUpId;
    private UUID patientId;

    @BeforeEach
    void setUp() {
        followUpId = UUID.randomUUID();
        patientId = UUID.randomUUID();

        followUpEntity = new FollowUpEntity();
        followUpEntity.setUuid(followUpId);
        followUpEntity.setDueDate(LocalDate.now().plusDays(3));
        followUpEntity.setPatientId(patientId);
        followUpEntity.setPatientName("Alice Smith");
        followUpEntity.setType("Session 1");
        followUpEntity.setPriority("Medium");
        followUpEntity.setStatus("Pending");
        followUpEntity.setActive(true);
        followUpEntity.setIsDelete(false);

        followUpResponse = FollowUpResponse.builder()
                .uuid(followUpId)
                .dueDate(LocalDate.now().plusDays(3))
                .patientId(patientId)
                .patientName("Alice Smith")
                .type("Session 1")
                .priority("Medium")
                .status("Pending")
                .build();
    }

    @Test
    void testGetAllFollowUps() {
        org.springframework.data.domain.Page<FollowUpResponse> page =
                new org.springframework.data.domain.PageImpl<>(List.of(followUpResponse), org.springframework.data.domain.PageRequest.of(0, 10), 1);

        Mockito.when(followUpCustomRepository.getFollowUpList(anyString(), Mockito.anyInt(), Mockito.anyInt()))
                .thenReturn(Mono.just(page));

        StepVerifier.create(followUpService.getAllFollowUps("Session", 0, 10))
                .assertNext(response -> {
                    assertNotNull(response);
                    List<FollowUpResponse> list = (List<FollowUpResponse>) response.getResult();
                    assertEquals(1, list.size());
                    assertEquals("Session 1", list.get(0).getType());
                    assertEquals("Pending", list.get(0).getStatus());
                })
                .verifyComplete();
    }

    @Test
    void testGetFollowUpById_Success() {
        Mockito.when(followUpRepository.findById(followUpId))
                .thenReturn(Mono.just(followUpEntity));

        StepVerifier.create(followUpService.getFollowUpById(followUpId))
                .assertNext(response -> {
                    assertNotNull(response);
                    FollowUpResponse resp = (FollowUpResponse) response.getResult();
                    assertEquals("Session 1", resp.getType());
                    assertEquals("Pending", resp.getStatus());
                })
                .verifyComplete();
    }

    @Test
    void testUpdateFollowUpStatus_Success() {
        Mockito.when(followUpRepository.findById(followUpId))
                .thenReturn(Mono.just(followUpEntity));

        Mockito.when(followUpRepository.save(any(FollowUpEntity.class)))
                .thenReturn(Mono.just(followUpEntity));

        StepVerifier.create(followUpService.updateFollowUpStatus(followUpId, "Completed"))
                .assertNext(response -> {
                    assertNotNull(response);
                    assertNotNull(response.getResult());
                })
                .verifyComplete();
    }

    @Test
    void testUpdateFollowUpStatus_WithDescription_Success() {
        Mockito.when(followUpRepository.findById(followUpId))
                .thenReturn(Mono.just(followUpEntity));

        Mockito.when(followUpRepository.save(any(FollowUpEntity.class)))
                .thenReturn(Mono.just(followUpEntity));

        StepVerifier.create(followUpService.updateFollowUpStatus(followUpId, "Completed", "Patient completed therapy sessions."))
                .assertNext(response -> {
                    assertNotNull(response);
                    assertNotNull(response.getResult());
                })
                .verifyComplete();
    }

    @Test
    void testDeleteFollowUp_Success() {
        Mockito.when(followUpRepository.findById(followUpId))
                .thenReturn(Mono.just(followUpEntity));

        Mockito.when(followUpRepository.save(any(FollowUpEntity.class)))
                .thenReturn(Mono.just(followUpEntity));

        StepVerifier.create(followUpService.deleteFollowUp(followUpId))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testPatientCreation_AutoGeneratesFollowUps() {
        PatientEntity patientEntity = new PatientEntity();
        patientEntity.setUuid(patientId);
        patientEntity.setName("Alice Smith");
        patientEntity.setPhoneNumber("9876543210");
        patientEntity.setDateOfBirth(LocalDate.of(1990, 1, 1));
        patientEntity.setNumberOfSessions(3);
        patientEntity.setFollowUpInterval(3);
        patientEntity.setIsDelete(false);

        Mockito.when(patientRepository.existsByPhoneNumberAndIsDeleteFalse("9876543210"))
                .thenReturn(Mono.just(false));
        Mockito.when(patientRepository.existsByUserIdAndEmailOrPhone(any(), any(), any()))
                .thenReturn(Mono.just(false));
        Mockito.when(patientRepository.existsByUserIdAndEmailOrPhoneExcludingUuid(any(), any(), any(), any()))
                .thenReturn(Mono.just(false));

        Mockito.when(patientRepository.findLatestIdNumberByPrefix(anyString()))
                .thenReturn(Mono.empty());

        Mockito.when(patientRepository.save(any(PatientEntity.class)))
                .thenReturn(Mono.just(patientEntity));

        Mockito.when(followUpRepository.saveAll(any(Iterable.class)))
                .thenReturn(Flux.just(followUpEntity));

        Mockito.when(userRepository.findById(any(UUID.class)))
                .thenReturn(Mono.empty());

        Mockito.when(notificationService.triggerFollowUpReminders())
                .thenReturn(Mono.just(new com.erp.system.payload.response.ApiResponse()));

        CreatePatientRequest request = CreatePatientRequest.builder()
                .name("Alice Smith")
                .phoneNumber("9876543210")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .assignedDoctor(UUID.randomUUID())
                .numberOfSessions(3)
                .followUpInterval(3)
                .reasons("Joint Pain")
                .build();


        StepVerifier.create(patientService.createPatient(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();

        Mockito.verify(followUpRepository, Mockito.times(1)).saveAll(any(Iterable.class));
    }
}
