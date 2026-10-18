package com.erp.system.service.impl;

import com.erp.system.payload.request.CreateDoctorRequest;
import com.erp.system.payload.request.UpdateDoctorRequest;
import com.erp.system.payload.response.DoctorResponse;
import com.erp.system.persistence.entity.DoctorEntity;
import com.erp.system.persistence.entity.UserEntity;
import com.erp.system.persistence.repository.DoctorRepository;
import com.erp.system.persistence.repository.UserRepository;
import com.erp.system.service.doctor.DoctorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.password.PasswordEncoder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

@SpringBootTest
class DoctorServiceImplTest {

    @Autowired
    private DoctorService doctorService;

    @MockBean
    private DoctorRepository doctorRepository;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private com.erp.system.persistence.repository.RolesRepository rolesRepository;

    @MockBean
    private PasswordEncoder passwordEncoder;

    @MockBean
    private com.erp.system.persistence.custom.repository.DoctorCustomRepository doctorCustomRepository;

    private DoctorEntity doctorEntity;
    private UserEntity userEntity;
    private DoctorResponse doctorResponse;
    private UUID doctorId;
    private UUID userId;

    @BeforeEach
    void setUp() {
        Mockito.when(rolesRepository.findByRoleNameIgnoreCaseAndIsDeleteFalse(anyString()))
                .thenReturn(Mono.just(com.erp.system.persistence.entity.RolesEntity.builder().uuid(UUID.randomUUID()).roleName("DOCTOR").build()));
        Mockito.when(doctorRepository.existsByUserIdAndEmailOrPhone(any(), any(), any()))
                .thenReturn(Mono.just(false));
        Mockito.when(doctorRepository.existsByUserIdAndEmailOrPhoneExcludingUuid(any(), any(), any(), any()))
                .thenReturn(Mono.just(false));

        doctorId = UUID.randomUUID();
        userId = UUID.randomUUID();

        doctorEntity = new DoctorEntity();
        doctorEntity.setUuid(doctorId);
        doctorEntity.setUserId(userId);
        doctorEntity.setSpeciality("Cardiology");
        doctorEntity.setDegree("MD");
        doctorEntity.setExperience("10 Years");
        doctorEntity.setFees(BigDecimal.valueOf(500));
        doctorEntity.setSalary(BigDecimal.valueOf(50000));
        doctorEntity.setAddress1("Address line 1");
        doctorEntity.setAddress2("Address line 2");
        doctorEntity.setAbout("Cardiologist expert");
        doctorEntity.setActive(true);
        doctorEntity.setIsDelete(false);

        userEntity = new UserEntity();
        userEntity.setId(userId);
        userEntity.setName("Dr. John Smith");
        userEntity.setEmail("john.smith@example.com");
        userEntity.setPhone("9876543210");
        userEntity.setRoleId(UUID.randomUUID());
        userEntity.setActive(true);

        doctorResponse = DoctorResponse.builder()
                .uuid(doctorId)
                .userId(userId)
                .name("Dr. John Smith")
                .email("john.smith@example.com")
                .phone("9876543210")
                .speciality("Cardiology")
                .degree("MD")
                .experience("10 Years")
                .fees(BigDecimal.valueOf(500))
                .salary(BigDecimal.valueOf(50000))
                .address1("Address line 1")
                .address2("Address line 2")
                .about("Cardiologist expert")
                .active(true)
                .createdAt(LocalDateTime.now())
                .modifiedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testGetAllDoctors() {
        org.springframework.data.domain.Page<DoctorResponse> page =
                new org.springframework.data.domain.PageImpl<>(List.of(doctorResponse), org.springframework.data.domain.PageRequest.of(0, 10), 1);

        Mockito.when(doctorCustomRepository.getDoctorList(anyString(), Mockito.anyInt(), Mockito.anyInt()))
                .thenReturn(Mono.just(page));

        StepVerifier.create(doctorService.getAllDoctors("John", 0, 10))
                .assertNext(response -> {
                    assertNotNull(response);
                    assertNotNull(response.getResult());
                    List<DoctorResponse> list = (List<DoctorResponse>) response.getResult();
                    assertEquals(1, list.size());
                    assertEquals("Dr. John Smith", list.get(0).getName());
                })
                .verifyComplete();
    }

    @Test
    void testGetDoctorById_Success() {
        Mockito.when(doctorRepository.findJoinedById(doctorId))
                .thenReturn(Mono.just(doctorResponse));

        StepVerifier.create(doctorService.getDoctorById(doctorId))
                .assertNext(response -> {
                    assertNotNull(response);
                    DoctorResponse resp = (DoctorResponse) response.getResult();
                    assertEquals("Dr. John Smith", resp.getName());
                })
                .verifyComplete();
    }

    @Test
    void testCreateDoctor_Success() {
        Mockito.when(userRepository.existsByEmail("john.smith@example.com"))
                .thenReturn(Mono.just(false));

        Mockito.when(passwordEncoder.encode(anyString()))
                .thenReturn("encodedPassword");

        Mockito.when(userRepository.save(any(UserEntity.class)))
                .thenReturn(Mono.just(userEntity));

        Mockito.when(doctorRepository.save(any(DoctorEntity.class)))
                .thenReturn(Mono.just(doctorEntity));

        CreateDoctorRequest request = CreateDoctorRequest.builder()
                .name("Dr. John Smith")
                .email("john.smith@example.com")
                .phone("9876543210")
                .speciality("Cardiology")
                .degree("MD")
                .experience("10 Years")
                .fees(BigDecimal.valueOf(500))
                .salary(BigDecimal.valueOf(50000))
                .address1("Address line 1")
                .address2("Address line 2")
                .about("Cardiologist expert")
                .build();

        StepVerifier.create(doctorService.createDoctor(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testUpdateDoctor_Success() {
        Mockito.when(doctorRepository.findById(doctorId))
                .thenReturn(Mono.just(doctorEntity));

        Mockito.when(userRepository.findById(userId))
                .thenReturn(Mono.just(userEntity));

        Mockito.when(userRepository.save(any(UserEntity.class)))
                .thenReturn(Mono.just(userEntity));

        Mockito.when(doctorRepository.save(any(DoctorEntity.class)))
                .thenReturn(Mono.just(doctorEntity));

        UpdateDoctorRequest request = UpdateDoctorRequest.builder()
                .uuid(doctorId)
                .name("Dr. John Smith Updated")
                .email("john.smith@example.com")
                .phone("9876543210")
                .speciality("Cardiology")
                .degree("MD")
                .experience("10 Years")
                .fees(BigDecimal.valueOf(500))
                .salary(BigDecimal.valueOf(50000))
                .address1("Address line 1")
                .address2("Address line 2")
                .about("Cardiologist expert")
                .active(true)
                .build();

        StepVerifier.create(doctorService.updateDoctor(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testDeleteDoctor_Success() {
        Mockito.when(doctorRepository.findById(doctorId))
                .thenReturn(Mono.just(doctorEntity));

        Mockito.when(doctorRepository.save(any(DoctorEntity.class)))
                .thenReturn(Mono.just(doctorEntity));

        Mockito.when(userRepository.findById(userId))
                .thenReturn(Mono.just(userEntity));

        Mockito.when(userRepository.save(any(UserEntity.class)))
                .thenReturn(Mono.just(userEntity));

        StepVerifier.create(doctorService.deleteDoctor(doctorId))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testUpdateAvailability_Success() {
        Mockito.when(doctorRepository.findById(doctorId))
                .thenReturn(Mono.just(doctorEntity));

        Mockito.when(doctorRepository.save(any(DoctorEntity.class)))
                .thenReturn(Mono.just(doctorEntity));

        StepVerifier.create(doctorService.updateAvailability(doctorId, false))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }
}
