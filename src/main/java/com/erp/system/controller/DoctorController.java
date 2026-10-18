package com.erp.system.controller;

import com.erp.system.common.util.CommonUtils;
import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.payload.request.CreateDoctorRequest;
import com.erp.system.payload.request.UpdateDoctorRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.service.doctor.DoctorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;
    private final MessageSource messageSource;

    @GetMapping("/all")
    public Mono<ResponseEntity<ApiGetResponse>> getAllDoctors(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return doctorService.getAllDoctors(search, page, size)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @GetMapping("/dropdown")
    public Mono<ResponseEntity<ApiGetResponse>> getAllDoctorsNameDropdown() {
        return doctorService.getAllDoctorsNameDropdown()
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiGetResponse>> getDoctorById(@PathVariable UUID id) {
        return doctorService.getDoctorById(id)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @PostMapping("/create")
    public Mono<ResponseEntity<ApiResponse>> createDoctor(
            @RequestHeader(value = "userId", required = false) UUID headerUserId,
            @Valid @RequestBody CreateDoctorRequest request) {
        if (request.getUserId() == null && headerUserId != null) {
            request.setUserId(headerUserId);
        }
        return doctorService.createDoctor(request)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @PutMapping("/update")
    public Mono<ResponseEntity<ApiResponse>> updateDoctor(
            @RequestHeader(value = "userId", required = false) UUID headerUserId,
            @Valid @RequestBody UpdateDoctorRequest request) {
        if (request.getUserId() == null && headerUserId != null) {
            request.setUserId(headerUserId);
        }
        return doctorService.updateDoctor(request)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @PatchMapping("/update/status/{id}/{status}")
    public Mono<ResponseEntity<ApiResponse>> updateStatus(@PathVariable UUID id, @PathVariable("status") Boolean active) {
        return doctorService.updateStatus(id, active)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @PatchMapping("/update/availability/{id}/{available}")
    public Mono<ResponseEntity<ApiResponse>> updateAvailability(@PathVariable UUID id, @PathVariable("available") Boolean available) {
        return doctorService.updateAvailability(id, available)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse>> deleteDoctor(@PathVariable UUID id) {
        return doctorService.deleteDoctor(id)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }
}
