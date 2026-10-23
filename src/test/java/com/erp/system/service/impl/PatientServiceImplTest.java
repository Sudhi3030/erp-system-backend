package com.erp.system.service.impl;

import com.erp.system.payload.request.CreatePatientRequest;
import com.erp.system.payload.request.UpdatePatientRequest;
import com.erp.system.payload.response.PatientResponse;
import com.erp.system.persistence.entity.PatientEntity;
import com.erp.system.persistence.repository.PatientRepository;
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
class PatientServiceImplTest {

    @Autowired
    private PatientService patientService;

    @MockBean
    private PatientRepository patientRepository;

    @MockBean
    private com.erp.system.persistence.repository.FollowUpRepository followUpRepository;

    @MockBean
    private com.erp.system.persistence.repository.UserRepository userRepository;

    @MockBean
    private com.erp.system.persistence.repository.DoctorRepository doctorRepository;

    @MockBean
    private NotificationService notificationService;

    @MockBean
    private com.erp.system.persistence.custom.repository.PatientCustomRepository patientCustomRepository;

    private PatientEntity patientEntity;
    private UUID patientId;
    private UUID doctorId;

    @BeforeEach
    void setUp() {
        patientId = UUID.randomUUID();
        doctorId = UUID.randomUUID();

        com.erp.system.persistence.entity.DoctorEntity doctor = new com.erp.system.persistence.entity.DoctorEntity();
        doctor.setUuid(doctorId);
        doctor.setName("Dr. Smith");
        Mockito.when(doctorRepository.findById(doctorId)).thenReturn(Mono.just(doctor));

        patientEntity = new PatientEntity();
        patientEntity.setUuid(patientId);
        patientEntity.setPatientId("PID-001");
        patientEntity.setIdNumber("PAT-12345");
        patientEntity.setName("John Doe");
        patientEntity.setEmail("john.doe@example.com");
        patientEntity.setPhoneNumber("9876543210");
        patientEntity.setDateOfBirth(LocalDate.of(1990, 1, 1));
        patientEntity.setAge(36);
        patientEntity.setGender("Male");
        patientEntity.setOccupation("Engineer");
        patientEntity.setAddress("123 Main St");
        patientEntity.setLeadSource("Google");
        patientEntity.setAssignedDoctor(doctorId);
        patientEntity.setActive(true);
        patientEntity.setIsDelete(false);
    }

    @Test
    void testGetAllPatients() {
        PatientResponse patientResponse = PatientResponse.builder()
                .uuid(patientId)
                .patientId("PID-001")
                .idNumber("PAT-12345")
                .name("John Doe")
                .email("john.doe@example.com")
                .phoneNumber("9876543210")
                .assignedDoctor(doctorId)
                .active(true)
                .build();

        org.springframework.data.domain.Page<PatientResponse> page =
                new org.springframework.data.domain.PageImpl<>(List.of(patientResponse), org.springframework.data.domain.PageRequest.of(0, 10), 1L);

        Mockito.when(patientCustomRepository.getPatientList(any(), any()))
                .thenReturn(Mono.just(page));

        com.erp.system.payload.request.BaseRequest baseRequest = new com.erp.system.payload.request.BaseRequest();
        baseRequest.setSearchKey("John");
        baseRequest.setPageNo(0);
        baseRequest.setPageSize(10);

        StepVerifier.create(patientService.getAllPatients(baseRequest))
                .assertNext(response -> {
                    assertNotNull(response);
                    assertNotNull(response.getResult());
                    List<PatientResponse> list = (List<PatientResponse>) response.getResult();
                    assertEquals(1, list.size());
                    assertEquals("John Doe", list.get(0).getName());
                    assertEquals("Dr. Smith", list.get(0).getDoctorName());
                    assertEquals("PID-001", list.get(0).getPatientId());
                })
                .verifyComplete();
    }

    @Test
    void testGetAllPatients_SortedRecentlyAddedFirst() {
        PatientResponse olderPatient = PatientResponse.builder()
                .uuid(UUID.randomUUID())
                .idNumber("AIM2601001")
                .name("Older Patient")
                .createdAt(java.time.LocalDateTime.now().minusDays(5))
                .build();

        PatientResponse newerPatient = PatientResponse.builder()
                .uuid(UUID.randomUUID())
                .idNumber("AIM2601002")
                .name("Newer Patient")
                .createdAt(java.time.LocalDateTime.now())
                .build();

        org.springframework.data.domain.Page<PatientResponse> page =
                new org.springframework.data.domain.PageImpl<>(List.of(olderPatient, newerPatient), org.springframework.data.domain.PageRequest.of(0, 10), 2L);

        Mockito.when(patientCustomRepository.getPatientList(any(), any()))
                .thenReturn(Mono.just(page));

        com.erp.system.payload.request.BaseRequest baseRequest = new com.erp.system.payload.request.BaseRequest();

        StepVerifier.create(patientService.getAllPatients(baseRequest))
                .assertNext(response -> {
                    assertNotNull(response);
                    List<PatientResponse> list = (List<PatientResponse>) response.getResult();
                    assertEquals(2, list.size());
                    assertEquals("Newer Patient", list.get(0).getName());
                    assertEquals("Older Patient", list.get(1).getName());
                })
                .verifyComplete();
    }

    @Test
    void testGetPatientById_Success() {
        Mockito.when(patientRepository.findById(patientId))
                .thenReturn(Mono.just(patientEntity));

        StepVerifier.create(patientService.getPatientById(patientId))
                .assertNext(response -> {
                    assertNotNull(response);
                    PatientResponse patientResponse = (PatientResponse) response.getResult();
                    assertEquals("John Doe", patientResponse.getName());
                    assertEquals("Dr. Smith", patientResponse.getDoctorName());
                    assertEquals("PID-001", patientResponse.getPatientId());
                })
                .verifyComplete();
    }

    @Test
    void testCreatePatient_WithPatientIdAndAgeWithoutDob() {
        Mockito.when(patientRepository.existsByPhoneNumberAndIsDeleteFalse("9876543210"))
                .thenReturn(Mono.just(false));
        Mockito.when(patientRepository.existsByUserIdAndEmailOrPhone(any(), any(), any()))
                .thenReturn(Mono.just(false));
        Mockito.when(patientRepository.existsByUserIdAndEmailOrPhoneExcludingUuid(any(), any(), any(), any()))
                .thenReturn(Mono.just(false));

        Mockito.when(patientRepository.findLatestIdNumberByPrefix(anyString()))
                .thenReturn(Mono.empty());

        Mockito.when(patientRepository.save(any(PatientEntity.class)))
                .thenAnswer(invocation -> {
                    PatientEntity entity = invocation.getArgument(0);
                    assertEquals("CUSTOM-PID-99", entity.getPatientId());
                    assertEquals(45, entity.getAge());
                    assertNull(entity.getDateOfBirth());
                    return Mono.just(entity);
                });

        CreatePatientRequest request = CreatePatientRequest.builder()
                .patientId("CUSTOM-PID-99")
                .name("Alex NoDob")
                .email("alex@example.com")
                .phoneNumber("9876543210")
                .dateOfBirth(null)
                .age(45)
                .gender("Male")
                .occupation("Engineer")
                .address("123 Main St")
                .leadSource("Google")
                .assignedDoctor(doctorId)
                .build();

        StepVerifier.create(patientService.createPatient(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testCreatePatient_Success() {
        Mockito.when(patientRepository.existsByPhoneNumberAndIsDeleteFalse("9876543210"))
                .thenReturn(Mono.just(false));
        Mockito.when(patientRepository.existsByUserIdAndEmailOrPhone(any(), any(), any()))
                .thenReturn(Mono.just(false));
        Mockito.when(patientRepository.existsByUserIdAndEmailOrPhoneExcludingUuid(any(), any(), any(), any()))
                .thenReturn(Mono.just(false));

        Mockito.when(patientRepository.findLatestIdNumberByPrefix(anyString()))
                .thenReturn(Mono.empty());

        Mockito.when(patientRepository.save(any(PatientEntity.class)))
                .thenAnswer(invocation -> {
                    PatientEntity entity = invocation.getArgument(0);
                    assertTrue(entity.getIdNumber().startsWith("AIM"));
                    assertTrue(entity.getIdNumber().endsWith("01"));
                    return Mono.just(entity);
                });

        CreatePatientRequest request = CreatePatientRequest.builder()
                .name("John Doe")
                .email("john.doe@example.com")
                .phoneNumber("9876543210")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .gender("Male")
                .occupation("Engineer")
                .address("123 Main St")
                .leadSource("Google")
                .assignedDoctor(doctorId)
                .build();

        StepVerifier.create(patientService.createPatient(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testCreatePatient_SequentialIdGeneration() {
        LocalDate today = LocalDate.now();
        String year2Digit = String.format("%02d", today.getYear() % 100);
        String month2Digit = String.format("%02d", today.getMonthValue());
        String existingLatestId = "AIM" + year2Digit + "0" + month2Digit + "07";
        String expectedNextId = "AIM" + year2Digit + "0" + month2Digit + "08";

        Mockito.when(patientRepository.existsByPhoneNumberAndIsDeleteFalse("9876543210"))
                .thenReturn(Mono.just(false));
        Mockito.when(patientRepository.existsByUserIdAndEmailOrPhone(any(), any(), any()))
                .thenReturn(Mono.just(false));
        Mockito.when(patientRepository.existsByUserIdAndEmailOrPhoneExcludingUuid(any(), any(), any(), any()))
                .thenReturn(Mono.just(false));

        Mockito.when(patientRepository.findLatestIdNumberByPrefix(anyString()))
                .thenReturn(Mono.just(existingLatestId));

        Mockito.when(patientRepository.save(any(PatientEntity.class)))
                .thenAnswer(invocation -> {
                    PatientEntity entity = invocation.getArgument(0);
                    assertEquals(expectedNextId, entity.getIdNumber());
                    return Mono.just(entity);
                });

        CreatePatientRequest request = CreatePatientRequest.builder()
                .name("Jane Doe")
                .email("jane.doe@example.com")
                .phoneNumber("9876543210")
                .dateOfBirth(LocalDate.of(1992, 5, 15))
                .gender("Female")
                .occupation("Designer")
                .address("456 Park Ave")
                .leadSource("Referral")
                .assignedDoctor(doctorId)
                .build();

        StepVerifier.create(patientService.createPatient(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testUpdatePatient_Success() {
        Mockito.when(patientRepository.existsByUserIdAndEmailOrPhoneExcludingUuid(any(), any(), any(), any()))
                .thenReturn(Mono.just(false));

        Mockito.when(patientRepository.findById(patientId))
                .thenReturn(Mono.just(patientEntity));

        Mockito.when(patientRepository.save(any(PatientEntity.class)))
                .thenReturn(Mono.just(patientEntity));

        UpdatePatientRequest request = UpdatePatientRequest.builder()
                .uuid(patientId)
                .name("John Doe Updated")
                .email("john.doe@example.com")
                .phoneNumber("9876543210")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .gender("Male")
                .occupation("Engineer")
                .address("123 Main St")
                .leadSource("Google")
                .assignedDoctor(doctorId)
                .active(true)
                .build();

        StepVerifier.create(patientService.updatePatient(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testDeletePatient_Success() {
        Mockito.when(patientRepository.findById(patientId))
                .thenReturn(Mono.just(patientEntity));

        Mockito.when(patientRepository.save(any(PatientEntity.class)))
                .thenReturn(Mono.just(patientEntity));

        StepVerifier.create(patientService.deletePatient(patientId))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }
}
