package com.erp.system.controller;

import com.erp.system.common.util.CommonUtils;
import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.payload.request.BaseRequest;
import com.erp.system.payload.request.CreatePatientRequest;
import com.erp.system.payload.request.UpdatePatientRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.service.patient.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;
    private final MessageSource messageSource;

    @PostMapping("/all")
    public Mono<ResponseEntity<ApiGetResponse>> getAllPatients(
            @RequestBody(required = false) BaseRequest baseRequest) {
        BaseRequest req = baseRequest != null ? baseRequest : new BaseRequest();
        return patientService.getAllPatients(req)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @GetMapping("/all")
    public Mono<ResponseEntity<ApiGetResponse>> getAllPatientsGet(
            @RequestParam(required = false) String searchKey,
            @RequestParam(defaultValue = "0") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) UUID userId) {
        BaseRequest baseRequest = new BaseRequest();
        baseRequest.setSearchKey(searchKey);
        baseRequest.setPageNo(pageNo);
        baseRequest.setPageSize(pageSize);
        baseRequest.setUserId(userId);
        return patientService.getAllPatients(baseRequest)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiGetResponse>> getPatientById(@PathVariable String id) {
        try {
            UUID uuid = UUID.fromString(id);
            return patientService.getPatientById(uuid)
                    .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                    .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
        } catch (IllegalArgumentException e) {
            return patientService.getPatientByIdentifier(id)
                    .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                    .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
        }
    }

    @PostMapping("/create")
    public Mono<ResponseEntity<ApiResponse>> createPatient(
            @RequestHeader(value = "userId", required = false) UUID headerUserId,
            @Valid @RequestBody CreatePatientRequest request) {
        if (request.getUserId() == null && headerUserId != null) {
            request.setUserId(headerUserId);
        }
        return patientService.createPatient(request)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @PutMapping("/update")
    public Mono<ResponseEntity<ApiResponse>> updatePatient(
            @RequestHeader(value = "userId", required = false) UUID headerUserId,
            @Valid @RequestBody UpdatePatientRequest request) {
        if (request.getUserId() == null && headerUserId != null) {
            request.setUserId(headerUserId);
        }
        return patientService.updatePatient(request)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @PatchMapping("/update/status/{id}/{status}")
    public Mono<ResponseEntity<ApiResponse>> updateStatus(@PathVariable UUID id, @PathVariable("status") Boolean active) {
        return patientService.updateStatus(id, active)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse>> deletePatient(@PathVariable UUID id) {
        return patientService.deletePatient(id)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }
}
