package com.erp.system.controller;

import com.erp.system.common.util.CommonUtils;
import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.payload.request.UpdateFollowUpStatusRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.service.followup.FollowUpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/follow-ups")
@RequiredArgsConstructor
public class FollowUpController {

    private final FollowUpService followUpService;
    private final MessageSource messageSource;

    @GetMapping("/all")
    public Mono<ResponseEntity<ApiGetResponse>> getAllFollowUps(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return followUpService.getAllFollowUps(search, page, size)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @GetMapping(value = {"/{id}", "/{id}/status"})
    public Mono<ResponseEntity<ApiGetResponse>> getFollowUpById(@PathVariable UUID id) {
        return followUpService.getFollowUpById(id)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @RequestMapping(value = {"/{id}/status", "/{id}"}, method = {RequestMethod.PUT, RequestMethod.PATCH})
    public Mono<ResponseEntity<ApiGetResponse>> updateFollowUpStatus(
            @PathVariable UUID id,
            @RequestBody(required = false) UpdateFollowUpStatusRequest request,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String notes,
            @RequestParam(required = false) String remarks) {

        String finalStatus = (request != null && request.getStatus() != null && !request.getStatus().trim().isEmpty())
                ? request.getStatus().trim()
                : (status != null && !status.trim().isEmpty() ? status.trim() : null);

        String finalDesc = (request != null && request.getDescription() != null && !request.getDescription().trim().isEmpty())
                ? request.getDescription().trim()
                : (description != null && !description.trim().isEmpty()
                        ? description.trim()
                        : (notes != null && !notes.trim().isEmpty() ? notes.trim() : (remarks != null && !remarks.trim().isEmpty() ? remarks.trim() : null)));

        return followUpService.updateFollowUpStatus(id, finalStatus, finalDesc)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @PatchMapping("/update/status/{id}/{status}")
    public Mono<ResponseEntity<ApiGetResponse>> updateFollowUpStatusByPath(
            @PathVariable UUID id,
            @PathVariable String status,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String notes,
            @RequestParam(required = false) String remarks) {
        String finalDesc = description != null && !description.trim().isEmpty()
                ? description.trim()
                : (notes != null && !notes.trim().isEmpty() ? notes.trim() : (remarks != null && !remarks.trim().isEmpty() ? remarks.trim() : null));
        return followUpService.updateFollowUpStatus(id, status, finalDesc)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse>> deleteFollowUp(@PathVariable UUID id) {
        return followUpService.deleteFollowUp(id)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }
}
