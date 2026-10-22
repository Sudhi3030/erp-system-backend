package com.erp.system.service.impl;

import com.erp.system.payload.request.CreateDailyReportRequest;
import com.erp.system.payload.request.UpdateDailyReportStatusRequest;
import com.erp.system.payload.response.DailyReportResponse;
import com.erp.system.payload.response.DailyReportSummaryResponse;
import com.erp.system.persistence.custom.repository.DailyReportCustomRepository;
import com.erp.system.persistence.entity.DailyReportEntity;
import com.erp.system.persistence.entity.DoctorEntity;
import com.erp.system.persistence.repository.DailyReportRepository;
import com.erp.system.persistence.repository.DoctorRepository;
import com.erp.system.service.report.DailyReportService;
import com.erp.system.service.report.impl.DailyReportServiceImpl;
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
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class DailyReportServiceImplTest {

    @Mock
    private DailyReportRepository dailyReportRepository;

    @Mock
    private DailyReportCustomRepository dailyReportCustomRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private com.erp.system.mapper.DailyReportMapper dailyReportMapper;

    @InjectMocks
    private DailyReportServiceImpl dailyReportService;

    private DailyReportEntity reportEntity;
    private DailyReportResponse reportResponse;
    private DoctorEntity doctorEntity;
    private UUID reportId;
    private UUID doctorId;
    private LocalDate reportDate;

    @BeforeEach
    void setUp() {
        reportId = UUID.randomUUID();
        doctorId = UUID.randomUUID();
        reportDate = LocalDate.of(2026, 9, 15);

        doctorEntity = new DoctorEntity();
        doctorEntity.setUuid(doctorId);
        doctorEntity.setSpeciality("General Physician");
        doctorEntity.setActive(true);

        reportEntity = new DailyReportEntity();
        reportEntity.setUuid(reportId);
        reportEntity.setReportDate(reportDate);
        reportEntity.setDoctorId(doctorId);
        reportEntity.setDoctorsSubmitted(1);
        reportEntity.setTotalPatients(5);
        reportEntity.setTotalConsultations(3);
        reportEntity.setTotalTherapies(4);
        reportEntity.setTotalFollowUps(2);
        reportEntity.setTotalSocial(1);
        reportEntity.setTotalBoxCash(BigDecimal.valueOf(3500.00));
        reportEntity.setStatus("Pending Review");
        reportEntity.setSummary("Half day completed.");
        reportEntity.setActive(true);
        reportEntity.setIsDelete(false);

        reportResponse = DailyReportResponse.builder()
                .uuid(reportId)
                .reportDate(reportDate)
                .doctorId(doctorId)
                .doctorName("Dr. Ananya Sharma")
                .doctorsSubmitted(1)
                .totalPatients(5)
                .totalConsultations(3)
                .totalTherapies(4)
                .totalFollowUps(2)
                .totalSocial(1)
                .totalBoxCash(BigDecimal.valueOf(3500.00))
                .status("Pending Review")
                .summary("Half day completed.")
                .active(true)
                .createdAt(LocalDateTime.now())
                .modifiedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testGetAllDailyReports() {
        org.springframework.data.domain.Page<DailyReportResponse> page =
                new org.springframework.data.domain.PageImpl<>(List.of(reportResponse), org.springframework.data.domain.PageRequest.of(0, 10), 1L);

        Mockito.when(dailyReportCustomRepository.getDailyReportList(any(), any(), any(), any(), Mockito.anyInt(), Mockito.anyInt()))
                .thenReturn(Mono.just(page));

        StepVerifier.create(dailyReportService.getAllDailyReports(null, null, null, null, 0, 10))
                .assertNext(response -> {
                    assertNotNull(response);
                    assertNotNull(response.getResult());
                    List<DailyReportResponse> list = (List<DailyReportResponse>) response.getResult();
                    assertEquals(1, list.size());
                    assertEquals(5, list.get(0).getTotalPatients());
                })
                .verifyComplete();
    }

    @Test
    void testGetDailyReportByDate() {
        org.springframework.data.domain.Page<DailyReportResponse> page =
                new org.springframework.data.domain.PageImpl<>(List.of(reportResponse), org.springframework.data.domain.PageRequest.of(0, 10), 1L);

        Mockito.when(dailyReportCustomRepository.getDailyReportList(Mockito.eq(reportDate), Mockito.eq(reportDate), any(), any(), Mockito.anyInt(), Mockito.anyInt()))
                .thenReturn(Mono.just(page));

        StepVerifier.create(dailyReportService.getDailyReportByDate(reportDate))
                .assertNext(response -> {
                    assertNotNull(response);
                    DailyReportSummaryResponse summary = (DailyReportSummaryResponse) response.getResult();
                    assertEquals(reportDate, summary.getReportDate());
                    assertEquals(1, summary.getTotalDoctors());
                    assertEquals(5, summary.getTotalPatients());
                    assertEquals(BigDecimal.valueOf(3500.00), summary.getTotalBoxCash());
                })
                .verifyComplete();
    }

    @Test
    void testCreateOrUpdateDailyReport_Success() {
        Mockito.when(doctorRepository.findById(doctorId))
                .thenReturn(Mono.just(doctorEntity));

        Mockito.when(dailyReportRepository.findByReportDateAndDoctorIdAndIsDeleteFalse(reportDate, doctorId))
                .thenReturn(Mono.empty());

        Mockito.when(dailyReportRepository.save(any(DailyReportEntity.class)))
                .thenReturn(Mono.just(reportEntity));

        Mockito.when(dailyReportMapper.toEntity(any(CreateDailyReportRequest.class)))
                .thenReturn(reportEntity);

        CreateDailyReportRequest request = CreateDailyReportRequest.builder()
                .reportDate(reportDate)
                .doctorId(doctorId)
                .doctorsSubmitted(1)
                .totalPatients(5)
                .totalConsultations(3)
                .totalTherapies(4)
                .totalBoxCash(BigDecimal.valueOf(3500.00))
                .summary("Full day completed.")
                .build();

        StepVerifier.create(dailyReportService.createOrUpdateDailyReport(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testMarkDateAsReviewed() {
        Mockito.when(dailyReportRepository.findAllByReportDateAndIsDeleteFalse(reportDate))
                .thenReturn(Flux.just(reportEntity));

        Mockito.when(dailyReportRepository.save(any(DailyReportEntity.class)))
                .thenReturn(Mono.just(reportEntity));

        UpdateDailyReportStatusRequest request = UpdateDailyReportStatusRequest.builder()
                .reportDate(reportDate)
                .status("Reviewed")
                .reviewedBy(UUID.randomUUID())
                .build();

        StepVerifier.create(dailyReportService.markDateAsReviewed(request))
                .assertNext(response -> {
                    assertNotNull(response);
                    assertEquals("Reviewed", reportEntity.getStatus());
                })
                .verifyComplete();
    }
}
