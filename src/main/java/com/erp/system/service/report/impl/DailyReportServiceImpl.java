package com.erp.system.service.report.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.mapper.DailyReportMapper;
import com.erp.system.payload.request.CreateDailyReportRequest;
import com.erp.system.payload.request.UpdateDailyReportStatusRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.DailyReportSummaryResponse;
import com.erp.system.persistence.custom.repository.DailyReportCustomRepository;
import com.erp.system.persistence.entity.DailyReportEntity;
import com.erp.system.persistence.repository.DailyReportRepository;
import com.erp.system.persistence.repository.DoctorRepository;
import com.erp.system.service.report.DailyReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DailyReportServiceImpl implements DailyReportService {

    private final DailyReportRepository dailyReportRepository;
    private final DailyReportCustomRepository dailyReportCustomRepository;
    private final DoctorRepository doctorRepository;
    private final DailyReportMapper dailyReportMapper;

    @Override
    public Mono<ApiGetResponse> getAllDailyReports(LocalDate fromDate, LocalDate toDate, UUID doctorId, String search, int page, int size) {
        return dailyReportCustomRepository.getDailyReportList(fromDate, toDate, doctorId, search, page, size)
                .map(pageData -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(pageData.getContent());
                    apiGetResponse.setTotalElements(pageData.getTotalElements());
                    apiGetResponse.setNoOfElements(pageData.getNumberOfElements());
                    apiGetResponse.setNoOfPages(pageData.getTotalPages());
                    return apiGetResponse;
                });
    }

    @Override
    public Mono<ApiGetResponse> getDailyReportByDate(LocalDate reportDate) {
        return dailyReportCustomRepository.getDailyReportList(reportDate, reportDate, null, null, 0, 0)
                .flatMap(pageData -> {
                    List<com.erp.system.payload.response.DailyReportResponse> submissions = pageData.getContent();
                    int totalDoctors = submissions.size();
                    int totalPatients = submissions.stream().mapToInt(s -> s.getTotalPatients() != null ? s.getTotalPatients() : 0).sum();
                    int totalConsultations = submissions.stream().mapToInt(s -> s.getTotalConsultations() != null ? s.getTotalConsultations() : 0).sum();
                    int totalTherapies = submissions.stream().mapToInt(s -> s.getTotalTherapies() != null ? s.getTotalTherapies() : 0).sum();
                    BigDecimal totalBoxCash = submissions.stream()
                            .map(s -> s.getTotalBoxCash() != null ? s.getTotalBoxCash() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    boolean allReviewed = !submissions.isEmpty() && submissions.stream().allMatch(s -> "Reviewed".equalsIgnoreCase(s.getStatus()));
                    String dateStatus = allReviewed ? "Reviewed" : "Pending Review";

                    DailyReportSummaryResponse summary = DailyReportSummaryResponse.builder()
                            .reportDate(reportDate)
                            .status(dateStatus)
                            .totalDoctors(totalDoctors)
                            .totalPatients(totalPatients)
                            .totalConsultations(totalConsultations)
                            .totalTherapies(totalTherapies)
                            .totalBoxCash(totalBoxCash)
                            .doctorSubmissions(submissions)
                            .build();

                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(summary);
                    return Mono.just(apiGetResponse);
                });
    }

    @Transactional
    @Override
    public Mono<ApiResponse> createOrUpdateDailyReport(CreateDailyReportRequest request) {
        LocalDate date = request.getReportDate() != null ? request.getReportDate() : LocalDate.now();

        Mono<Void> doctorCheck = request.getDoctorId() != null
                ? doctorRepository.findById(request.getDoctorId())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.DOCTOR_NOT_FOUND))).then()
                : Mono.empty();

        return doctorCheck.then(dailyReportRepository.findByReportDateAndDoctorIdAndIsDeleteFalse(date, request.getDoctorId())
                .flatMap(existingEntity -> {
                    if (request.getDoctorsSubmitted() != null) existingEntity.setDoctorsSubmitted(request.getDoctorsSubmitted());
                    if (request.getTotalPatients() != null) existingEntity.setTotalPatients(request.getTotalPatients());
                    if (request.getTotalConsultations() != null) existingEntity.setTotalConsultations(request.getTotalConsultations());
                    if (request.getTotalTherapies() != null) existingEntity.setTotalTherapies(request.getTotalTherapies());
                    if (request.getTotalFollowUps() != null) existingEntity.setTotalFollowUps(request.getTotalFollowUps());
                    if (request.getTotalSocial() != null) existingEntity.setTotalSocial(request.getTotalSocial());
                    if (request.getTotalBoxCash() != null) existingEntity.setTotalBoxCash(request.getTotalBoxCash());
                    if (request.getSummary() != null) existingEntity.setSummary(request.getSummary());
                    existingEntity.setModifiedAt(LocalDateTime.now());
                    return dailyReportRepository.save(existingEntity);
                })
                .switchIfEmpty(Mono.defer(() -> {
                    DailyReportEntity entity = dailyReportMapper.toEntity(request);
                    entity.setUserId(request.getUserId());
                    entity.setReportDate(date);
                    if (entity.getDoctorsSubmitted() == null) entity.setDoctorsSubmitted(1);
                    if (entity.getTotalPatients() == null) entity.setTotalPatients(0);
                    if (entity.getTotalConsultations() == null) entity.setTotalConsultations(0);
                    if (entity.getTotalTherapies() == null) entity.setTotalTherapies(0);
                    if (entity.getTotalFollowUps() == null) entity.setTotalFollowUps(0);
                    if (entity.getTotalSocial() == null) entity.setTotalSocial(0);
                    if (entity.getTotalBoxCash() == null) entity.setTotalBoxCash(BigDecimal.ZERO);
                    if (entity.getStatus() == null) entity.setStatus("Pending Review");
                    entity.setActive(true);
                    entity.setIsDelete(false);
                    entity.setCreatedAt(LocalDateTime.now());
                    entity.setModifiedAt(LocalDateTime.now());
                    return dailyReportRepository.save(entity);
                }))
                .thenReturn(new ApiResponse()));
    }

    @Transactional
    @Override
    public Mono<ApiResponse> markDateAsReviewed(UpdateDailyReportStatusRequest request) {
        return dailyReportRepository.findAllByReportDateAndIsDeleteFalse(request.getReportDate())
                .flatMap(report -> {
                    report.setStatus(request.getStatus() != null ? request.getStatus() : "Reviewed");
                    report.setReviewedBy(request.getReviewedBy());
                    report.setReviewedAt(LocalDateTime.now());
                    report.setModifiedAt(LocalDateTime.now());
                    return dailyReportRepository.save(report);
                })
                .collectList()
                .thenReturn(new ApiResponse());
    }
}
