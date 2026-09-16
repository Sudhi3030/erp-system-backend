package com.erp.system.service.report;

import com.erp.system.payload.request.CreateDailyReportRequest;
import com.erp.system.payload.request.UpdateDailyReportStatusRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.UUID;

public interface DailyReportService {

    Mono<ApiGetResponse> getAllDailyReports(LocalDate fromDate, LocalDate toDate, UUID doctorId, String search, int page, int size);

    Mono<ApiGetResponse> getDailyReportByDate(LocalDate reportDate);

    Mono<ApiResponse> createOrUpdateDailyReport(CreateDailyReportRequest request);

    Mono<ApiResponse> markDateAsReviewed(UpdateDailyReportStatusRequest request);
}
