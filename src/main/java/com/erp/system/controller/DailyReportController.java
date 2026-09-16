package com.erp.system.controller;

import com.erp.system.payload.request.CreateDailyReportRequest;
import com.erp.system.payload.request.UpdateDailyReportStatusRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.service.report.DailyReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/daily-reports")
@RequiredArgsConstructor
public class DailyReportController {

    private final DailyReportService dailyReportService;

    @GetMapping
    public Mono<ResponseEntity<ApiGetResponse>> getAllDailyReports(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) UUID doctorId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return dailyReportService.getAllDailyReports(fromDate, toDate, doctorId, search, page, size)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/{date}")
    public Mono<ResponseEntity<ApiGetResponse>> getDailyReportByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return dailyReportService.getDailyReportByDate(date)
                .map(ResponseEntity::ok);
    }

    @PostMapping
    public Mono<ResponseEntity<ApiResponse>> createOrUpdateDailyReport(@RequestBody CreateDailyReportRequest request) {
        return dailyReportService.createOrUpdateDailyReport(request)
                .map(ResponseEntity::ok);
    }

    @PutMapping("/review")
    public Mono<ResponseEntity<ApiResponse>> markDateAsReviewed(@RequestBody UpdateDailyReportStatusRequest request) {
        return dailyReportService.markDateAsReviewed(request)
                .map(ResponseEntity::ok);
    }
}
