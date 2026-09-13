package com.erp.system.controller;

import com.erp.system.common.util.CommonUtils;
import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.payload.request.CreateSocialSubmissionRequest;
import com.erp.system.payload.request.ReviewSocialSubmissionRequest;
import com.erp.system.payload.request.UpdateSocialSubmissionRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.service.socialSubmission.SocialSubmissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/social-submissions")
@RequiredArgsConstructor
public class SocialSubmissionController {

    private final SocialSubmissionService socialSubmissionService;
    private final MessageSource messageSource;

    @GetMapping("/all")
    public Mono<ResponseEntity<ApiGetResponse>> getAllSubmissions(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String contentType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return socialSubmissionService.getAllSubmissions(search, status, contentType, page, size)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiGetResponse>> getSubmissionById(@PathVariable UUID id) {
        return socialSubmissionService.getSubmissionById(id)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @GetMapping("/doctor/{doctorId}")
    public Mono<ResponseEntity<ApiGetResponse>> getSubmissionsByDoctor(
            @PathVariable UUID doctorId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return socialSubmissionService.getSubmissionsByDoctor(doctorId, search, status, page, size)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @PostMapping("/create")
    public Mono<ResponseEntity<ApiResponse>> createSubmission(@Valid @RequestBody CreateSocialSubmissionRequest request) {
        return socialSubmissionService.createSubmission(request)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @PutMapping("/update")
    public Mono<ResponseEntity<ApiResponse>> updateSubmission(@Valid @RequestBody UpdateSocialSubmissionRequest request) {
        return socialSubmissionService.updateSubmission(request)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @PutMapping("/{id}/resubmit")
    public Mono<ResponseEntity<ApiResponse>> resubmitSubmission(
            @PathVariable UUID id,
            @RequestBody UpdateSocialSubmissionRequest request) {
        return socialSubmissionService.resubmitSubmission(id, request)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @PatchMapping("/{id}/review")
    public Mono<ResponseEntity<ApiResponse>> reviewSubmission(
            @PathVariable UUID id,
            @Valid @RequestBody ReviewSocialSubmissionRequest request) {
        return socialSubmissionService.reviewSubmission(id, request)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse>> deleteSubmission(@PathVariable UUID id) {
        return socialSubmissionService.deleteSubmission(id)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }
}
