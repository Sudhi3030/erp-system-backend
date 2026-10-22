package com.erp.system.service.impl;

import com.erp.system.payload.request.CreateConsultationRequest;
import com.erp.system.payload.request.UpdateConsultationRequest;
import com.erp.system.payload.response.ConsultationResponse;
import com.erp.system.persistence.entity.ConsultationEntity;
import com.erp.system.persistence.entity.FollowUpEntity;
import com.erp.system.persistence.entity.PatientEntity;
import com.erp.system.persistence.repository.ConsultationRepository;
import com.erp.system.persistence.repository.FollowUpRepository;
import com.erp.system.persistence.repository.PatientRepository;
import com.erp.system.service.consultation.ConsultationService;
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
class ConsultationServiceImplTest {

    @Autowired
    private ConsultationService consultationService;

    @MockBean
    private ConsultationRepository consultationRepository;

    @MockBean
    private PatientRepository patientRepository;

    @MockBean
    private FollowUpRepository followUpRepository;

    @MockBean
    private com.erp.system.persistence.repository.DoctorRepository doctorRepository;

    @MockBean
    private com.erp.system.persistence.repository.UserRepository userRepository;

    @MockBean
    private com.erp.system.persistence.custom.repository.ConsultationCustomRepository consultationCustomRepository;

    private ConsultationEntity consultationEntity;
    private PatientEntity patientEntity;
    private FollowUpEntity followUpEntity;

    private UUID consultationId;
    private UUID patientId;
    private UUID doctorId;

    @BeforeEach
    void setUp() {
        consultationId = UUID.randomUUID();
        patientId = UUID.randomUUID();
        doctorId = UUID.randomUUID();

        consultationEntity = new ConsultationEntity();
        consultationEntity.setUuid(consultationId);
        consultationEntity.setPatientId(patientId);
        consultationEntity.setDoctorId(doctorId);
        consultationEntity.setChiefComplaint("Severe lower back pain");
        consultationEntity.setHpi("Radiating down left leg");
        consultationEntity.setObservations("Tenderness at L4-L5");
        consultationEntity.setDiagnosis("Acute Lumbar Strain");
        consultationEntity.setTreatmentPlan("Mud therapy twice a week");
        consultationEntity.setFollowUpNeeded(true);
        consultationEntity.setFollowUpDate(LocalDate.now().plusDays(5));
        consultationEntity.setFollowUpType("Treatment Follow-up");
        consultationEntity.setPriority("Normal");
        consultationEntity.setFollowUpNotes("Assess range of motion");
        consultationEntity.setStatus("Locked");
        consultationEntity.setActive(true);
        consultationEntity.setIsDelete(false);

        patientEntity = new PatientEntity();
        patientEntity.setUuid(patientId);
        patientEntity.setName("Bob Smith");
        patientEntity.setPhoneNumber("9998887776");
        patientEntity.setIsDelete(false);

        followUpEntity = new FollowUpEntity();
        followUpEntity.setUuid(UUID.randomUUID());
        followUpEntity.setPatientId(patientId);
        followUpEntity.setPatientName("Bob Smith");
        followUpEntity.setStatus("Pending");
    }

    @Test
    void testGetAllConsultations() {
        ConsultationResponse consultationResponse = new ConsultationResponse();
        consultationResponse.setUuid(consultationId);
        consultationResponse.setPatientId(patientId);
        consultationResponse.setPatientName("Bob Smith");
        consultationResponse.setDoctorId(doctorId);
        consultationResponse.setChiefComplaint("Severe lower back pain");

        org.springframework.data.domain.Page<ConsultationResponse> page =
                new org.springframework.data.domain.PageImpl<>(List.of(consultationResponse), org.springframework.data.domain.PageRequest.of(0, 10), 1);

        Mockito.when(consultationCustomRepository.getConsultationList(any(), any(), any(), anyInt(), anyInt()))
                .thenReturn(Mono.just(page));

        StepVerifier.create(consultationService.getAllConsultations(patientId, doctorId, "pain", 0, 10))
                .assertNext(response -> {
                    assertNotNull(response);
                    List<ConsultationResponse> list = (List<ConsultationResponse>) response.getResult();
                    assertEquals(1, list.size());
                    assertEquals("Severe lower back pain", list.get(0).getChiefComplaint());
                    assertEquals("Bob Smith", list.get(0).getPatientName());
                })
                .verifyComplete();
    }

    @Test
    void testGetConsultationById_Success() {
        Mockito.when(consultationRepository.findById(consultationId))
                .thenReturn(Mono.just(consultationEntity));

        Mockito.when(patientRepository.findById(patientId))
                .thenReturn(Mono.just(patientEntity));

        StepVerifier.create(consultationService.getConsultationById(consultationId))
                .assertNext(response -> {
                    assertNotNull(response);
                    ConsultationResponse resp = (ConsultationResponse) response.getResult();
                    assertEquals("Severe lower back pain", resp.getChiefComplaint());
                    assertEquals("Bob Smith", resp.getPatientName());
                })
                .verifyComplete();
    }

    @Test
    void testCreateConsultation_WithFollowUp() {
        Mockito.when(patientRepository.findById(patientId))
                .thenReturn(Mono.just(patientEntity));

        Mockito.when(consultationRepository.save(any(ConsultationEntity.class)))
                .thenReturn(Mono.just(consultationEntity));

        Mockito.when(followUpRepository.save(any(FollowUpEntity.class)))
                .thenReturn(Mono.just(followUpEntity));

        CreateConsultationRequest request = CreateConsultationRequest.builder()
                .patientId(patientId)
                .doctorId(doctorId)
                .chiefComplaint("Severe lower back pain")
                .observations("Tenderness at L4-L5")
                .diagnosis("Acute Lumbar Strain")
                .treatmentPlan("Mud therapy")
                .followUpNeeded(true)
                .followUpDate(LocalDate.now().plusDays(5))
                .followUpType("Treatment Follow-up")
                .priority("Normal")
                .followUpNotes("Assess range of motion")
                .status("Locked")
                .build();

        StepVerifier.create(consultationService.createConsultation(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();

        Mockito.verify(followUpRepository, Mockito.times(1)).save(any(FollowUpEntity.class));
    }

    @Test
    void testCreateConsultation_WithoutFollowUp() {
        Mockito.when(patientRepository.findById(patientId))
                .thenReturn(Mono.just(patientEntity));

        Mockito.when(consultationRepository.save(any(ConsultationEntity.class)))
                .thenReturn(Mono.just(consultationEntity));

        CreateConsultationRequest request = CreateConsultationRequest.builder()
                .patientId(patientId)
                .doctorId(doctorId)
                .chiefComplaint("Severe lower back pain")
                .observations("Tenderness at L4-L5")
                .diagnosis("Acute Lumbar Strain")
                .treatmentPlan("Mud therapy")
                .followUpNeeded(false)
                .status("Locked")
                .build();

        StepVerifier.create(consultationService.createConsultation(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();

        Mockito.verify(followUpRepository, Mockito.never()).save(any(FollowUpEntity.class));
    }

    @Test
    void testUpdateConsultation_Success() {
        Mockito.when(consultationRepository.findById(consultationId))
                .thenReturn(Mono.just(consultationEntity));

        Mockito.when(patientRepository.findById(patientId))
                .thenReturn(Mono.just(patientEntity));

        Mockito.when(consultationRepository.save(any(ConsultationEntity.class)))
                .thenReturn(Mono.just(consultationEntity));

        UpdateConsultationRequest request = UpdateConsultationRequest.builder()
                .uuid(consultationId)
                .patientId(patientId)
                .doctorId(doctorId)
                .chiefComplaint("Severe lower back pain (Improved)")
                .observations("Tenderness reduced")
                .diagnosis("Acute Lumbar Strain")
                .treatmentPlan("Mud therapy")
                .followUpNeeded(false)
                .status("Locked")
                .active(true)
                .build();

        StepVerifier.create(consultationService.updateConsultation(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testDeleteConsultation_Success() {
        Mockito.when(consultationRepository.findById(consultationId))
                .thenReturn(Mono.just(consultationEntity));

        Mockito.when(consultationRepository.save(any(ConsultationEntity.class)))
                .thenReturn(Mono.just(consultationEntity));

        StepVerifier.create(consultationService.deleteConsultation(consultationId))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }
}
