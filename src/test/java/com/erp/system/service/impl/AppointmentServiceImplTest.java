package com.erp.system.service.impl;

import com.erp.system.payload.request.CreateAppointmentRequest;
import com.erp.system.payload.request.UpdateAppointmentRequest;
import com.erp.system.payload.response.AppointmentResponse;
import com.erp.system.persistence.entity.AppointmentEntity;
import com.erp.system.payload.enums.AppointmentStatus;
import com.erp.system.persistence.repository.AppointmentRepository;
import com.erp.system.persistence.repository.DoctorRepository;
import com.erp.system.persistence.repository.PatientRepository;
import com.erp.system.service.appointment.AppointmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

@SpringBootTest
class AppointmentServiceImplTest {

    @Autowired
    private AppointmentService appointmentService;

    @MockBean
    private AppointmentRepository appointmentRepository;

    @MockBean
    private PatientRepository patientRepository;

    @MockBean
    private DoctorRepository doctorRepository;

    @MockBean
    private com.erp.system.persistence.custom.repository.AppointmentCustomRepository appointmentCustomRepository;

    private AppointmentEntity appointmentEntity;
    private AppointmentResponse appointmentResponse;
    private UUID appointmentId;
    private UUID patientId;
    private UUID doctorId;

    @BeforeEach
    void setUp() {
        appointmentId = UUID.randomUUID();
        patientId = UUID.randomUUID();
        doctorId = UUID.randomUUID();

        appointmentEntity = new AppointmentEntity();
        appointmentEntity.setUuid(appointmentId);
        appointmentEntity.setPatientId(patientId);
        appointmentEntity.setDoctorId(doctorId);
        appointmentEntity.setAppointmentDate(LocalDate.now());
        appointmentEntity.setAppointmentTime(LocalTime.of(10, 0));
        appointmentEntity.setStatus(AppointmentStatus.SCHEDULED);
        appointmentEntity.setActive(true);
        appointmentEntity.setIsDelete(false);

        appointmentResponse = AppointmentResponse.builder()
                .uuid(appointmentId)
                .patientId(patientId)
                .patientName("Meena Raj")
                .doctorId(doctorId)
                .doctorName("Dr. John Smith")
                .appointmentDate(LocalDate.now())
                .appointmentTime(LocalTime.of(10, 0))
                .status(AppointmentStatus.SCHEDULED)
                .fees(BigDecimal.valueOf(1400))
                .active(true)
                .createdAt(LocalDateTime.now())
                .modifiedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testGetAllAppointments() {
        com.erp.system.payload.request.BaseRequest baseRequest = new com.erp.system.payload.request.BaseRequest();
        baseRequest.setSearchKey("Meena");
        baseRequest.setPageNo(0);
        baseRequest.setPageSize(10);

        org.springframework.data.domain.Page<AppointmentResponse> page =
                new org.springframework.data.domain.PageImpl<>(List.of(appointmentResponse), org.springframework.data.domain.PageRequest.of(0, 10), 1);

        Mockito.when(appointmentCustomRepository.getAppointmentList(any(com.erp.system.payload.request.BaseRequest.class)))
                .thenReturn(Mono.just(page));

        StepVerifier.create(appointmentService.getAllAppointments(baseRequest))
                .assertNext(response -> {
                    assertNotNull(response);
                    assertNotNull(response.getResult());
                    org.springframework.data.domain.Page<AppointmentResponse> resultPage =
                            (org.springframework.data.domain.Page<AppointmentResponse>) response.getResult();
                    assertEquals(1, resultPage.getContent().size());
                    assertEquals("Meena Raj", resultPage.getContent().get(0).getPatientName());
                })
                .verifyComplete();
    }

    @Test
    void testGetAppointmentById_Success() {
        Mockito.when(appointmentRepository.findJoinedById(appointmentId))
                .thenReturn(Mono.just(appointmentResponse));

        StepVerifier.create(appointmentService.getAppointmentById(appointmentId))
                .assertNext(response -> {
                    assertNotNull(response);
                    AppointmentResponse resp = (AppointmentResponse) response.getResult();
                    assertEquals("Meena Raj", resp.getPatientName());
                })
                .verifyComplete();
    }

    @Test
    void testCreateAppointment_Success() {
        Mockito.when(patientRepository.existsById(patientId))
                .thenReturn(Mono.just(true));

        Mockito.when(doctorRepository.existsById(doctorId))
                .thenReturn(Mono.just(true));

        Mockito.when(appointmentRepository.save(any(AppointmentEntity.class)))
                .thenReturn(Mono.just(appointmentEntity));

        CreateAppointmentRequest request = CreateAppointmentRequest.builder()
                .patientId(patientId)
                .doctorId(doctorId)
                .appointmentDate(LocalDate.now())
                .appointmentTime(LocalTime.of(10, 0))
                .build();

        StepVerifier.create(appointmentService.createAppointment(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testUpdateAppointment_Success() {
        Mockito.when(appointmentRepository.findById(appointmentId))
                .thenReturn(Mono.just(appointmentEntity));

        Mockito.when(patientRepository.existsById(patientId))
                .thenReturn(Mono.just(true));

        Mockito.when(doctorRepository.existsById(doctorId))
                .thenReturn(Mono.just(true));

        Mockito.when(appointmentRepository.save(any(AppointmentEntity.class)))
                .thenReturn(Mono.just(appointmentEntity));

        UpdateAppointmentRequest request = UpdateAppointmentRequest.builder()
                .uuid(appointmentId)
                .patientId(patientId)
                .doctorId(doctorId)
                .appointmentDate(LocalDate.now())
                .appointmentTime(LocalTime.of(10, 0))
                .status(AppointmentStatus.SCHEDULED)
                .build();

        StepVerifier.create(appointmentService.updateAppointment(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testCompleteAppointment_Success() {
        Mockito.when(appointmentRepository.findById(appointmentId))
                .thenReturn(Mono.just(appointmentEntity));

        Mockito.when(appointmentRepository.save(any(AppointmentEntity.class)))
                .thenReturn(Mono.just(appointmentEntity));

        StepVerifier.create(appointmentService.completeAppointment(appointmentId))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testCancelAppointment_Success() {
        Mockito.when(appointmentRepository.findById(appointmentId))
                .thenReturn(Mono.just(appointmentEntity));

        Mockito.when(appointmentRepository.save(any(AppointmentEntity.class)))
                .thenReturn(Mono.just(appointmentEntity));

        StepVerifier.create(appointmentService.cancelAppointment(appointmentId, "Patient changed mind"))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testDeleteAppointment_Success() {
        Mockito.when(appointmentRepository.findById(appointmentId))
                .thenReturn(Mono.just(appointmentEntity));

        Mockito.when(appointmentRepository.save(any(AppointmentEntity.class)))
                .thenReturn(Mono.just(appointmentEntity));

        StepVerifier.create(appointmentService.deleteAppointment(appointmentId, "Duplicate entry"))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }
}
