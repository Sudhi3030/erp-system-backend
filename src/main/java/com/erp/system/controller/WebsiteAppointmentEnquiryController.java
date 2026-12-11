package com.erp.system.controller;

import com.erp.system.common.util.CommonUtils;
import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.payload.request.UpdateEnquiryStatusRequest;
import com.erp.system.payload.request.UpdateWhatsAppStatusRequest;
import com.erp.system.payload.request.WebsiteAppointmentEnquiryRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.service.website.WebsiteAppointmentEnquiryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/website/enquiries")
@RequiredArgsConstructor
public class WebsiteAppointmentEnquiryController {

    private final WebsiteAppointmentEnquiryService enquiryService;
    private final MessageSource messageSource;

    /**
     * API 1: Create Website Enquiry (Public - website visitors submit without ERP login)
     */
    @PostMapping
    public Mono<ResponseEntity<ApiGetResponse>> createEnquiry(@Valid @RequestBody WebsiteAppointmentEnquiryRequest request) {
        return enquiryService.createEnquiry(request)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.CREATED, response)))
                .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }

    /**
     * API 2: Get All Website Enquiries (Protected - ERP authenticated users only)
     * Supports: page, size, status, search (by name or phone number)
     */
    @GetMapping
    public Mono<ResponseEntity<ApiGetResponse>> getAllEnquiries(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search) {
        return checkAuthentication()
                .then(Mono.defer(() -> enquiryService.getAllEnquiries(page, size, status, search)))
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    /**
     * API 2b: Get Enquiry Summary Counts in a single query (Protected - ERP authenticated users only)
     */
    @GetMapping("/summary")
    public Mono<ResponseEntity<ApiGetResponse>> getEnquirySummary() {
        return checkAuthentication()
                .then(Mono.defer(enquiryService::getEnquirySummary))
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    /**
     * API 3: Get Enquiry by ID (Protected - ERP authenticated users only)
     */
    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiGetResponse>> getEnquiryById(@PathVariable UUID id) {
        return checkAuthentication()
                .then(Mono.defer(() -> enquiryService.getEnquiryById(id)))
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    /**
     * API 4: Update Enquiry Status (Protected - ERP authenticated users only)
     */
    @PutMapping("/{id}/status")
    public Mono<ResponseEntity<ApiGetResponse>> updateEnquiryStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateEnquiryStatusRequest request) {
        return checkAuthentication()
                .then(Mono.defer(() -> enquiryService.updateEnquiryStatus(id, request)))
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    /**
     * API 5: Update WhatsApp Status (Protected - ERP authenticated users only)
     */
    @PutMapping("/{id}/whatsapp-status")
    public Mono<ResponseEntity<ApiGetResponse>> updateWhatsAppStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateWhatsAppStatusRequest request) {
        return checkAuthentication()
                .then(Mono.defer(() -> enquiryService.updateWhatsAppStatus(id, request)))
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    private Mono<Void> checkAuthentication() {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .filter(auth -> auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal()))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required")))
                .then();
    }
}
