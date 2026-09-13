package com.erp.system.controller;

import com.erp.system.common.util.CommonUtils;
import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.payload.request.ApproveRejectIncentiveRequest;
import com.erp.system.payload.request.CreateIncentiveApprovalRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.service.incentive.IncentiveApprovalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/incentive-approvals")
@RequiredArgsConstructor
public class IncentiveApprovalController {

    private final IncentiveApprovalService incentiveApprovalService;
    private final MessageSource messageSource;

    @GetMapping("/all")
    public Mono<ResponseEntity<ApiGetResponse>> getAllIncentiveApprovals(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String period,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return incentiveApprovalService.getAllIncentiveApprovals(search, status, period, page, size)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiGetResponse>> getIncentiveApprovalById(@PathVariable UUID id) {
        return incentiveApprovalService.getIncentiveApprovalById(id)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @GetMapping("/doctor/{doctorId}")
    public Mono<ResponseEntity<ApiGetResponse>> getIncentiveApprovalsByDoctorId(@PathVariable UUID doctorId) {
        return incentiveApprovalService.getIncentiveApprovalsByDoctorId(doctorId)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @PostMapping("/create")
    public Mono<ResponseEntity<ApiResponse>> createIncentiveApproval(@Valid @RequestBody CreateIncentiveApprovalRequest request) {
        return incentiveApprovalService.createIncentiveApproval(request)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @PatchMapping("/{id}/approve")
    public Mono<ResponseEntity<ApiResponse>> approveIncentive(
            @PathVariable UUID id,
            @RequestBody(required = false) ApproveRejectIncentiveRequest request) {
        String remarks = (request != null) ? request.getRemarks() : null;
        return incentiveApprovalService.approveIncentive(id, remarks)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @PatchMapping("/{id}/reject")
    public Mono<ResponseEntity<ApiResponse>> rejectIncentive(
            @PathVariable UUID id,
            @RequestBody(required = false) ApproveRejectIncentiveRequest request) {
        String remarks = (request != null) ? request.getRemarks() : null;
        return incentiveApprovalService.rejectIncentive(id, remarks)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse>> deleteIncentiveApproval(@PathVariable UUID id) {
        return incentiveApprovalService.deleteIncentiveApproval(id)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }
}
