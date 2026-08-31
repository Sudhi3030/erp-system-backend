package com.erp.system.service.impl;

import com.erp.system.payload.request.CreatePatientRequest;
import com.erp.system.payload.request.UpdatePatientRequest;
import com.erp.system.payload.response.PatientResponse;
import com.erp.system.persistence.entity.PatientEntity;
import com.erp.system.persistence.repository.PatientRepository;
import com.erp.system.service.PatientService;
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

    private PatientEntity patientEntity;
    private UUID patientId;
    private UUID doctorId;

    @BeforeEach
    void setUp() {
        patientId = UUID.randomUUID();
        doctorId = UUID.randomUUID();

        patientEntity = new PatientEntity();
        patientEntity.setUuid(patientId);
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
        Mockito.when(patientRepository.findAllBySearchAndPagination(anyString(), Mockito.anyInt(), Mockito.anyLong()))
                .thenReturn(Flux.just(patientEntity));

        Mockito.when(patientRepository.countBySearch(anyString()))
                .thenReturn(Mono.just(1L));

        StepVerifier.create(patientService.getAllPatients("John", 0, 10))
                .assertNext(response -> {
                    assertNotNull(response);
                    assertNotNull(response.getResult());
                    List<PatientResponse> list = (List<PatientResponse>) response.getResult();
                    assertEquals(1, list.size());
                    assertEquals("John Doe", list.get(0).getName());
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
                })
                .verifyComplete();
    }

    @Test
    void testCreatePatient_Success() {
        Mockito.when(patientRepository.existsByPhoneNumberAndIsDeleteFalse("9876543210"))
                .thenReturn(Mono.just(false));

        Mockito.when(patientRepository.save(any(PatientEntity.class)))
                .thenReturn(Mono.just(patientEntity));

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
    void testUpdatePatient_Success() {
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
