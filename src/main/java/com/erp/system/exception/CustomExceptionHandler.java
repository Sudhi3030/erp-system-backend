package com.erp.system.exception;



import com.erp.system.common.util.CommonUtils;
import com.erp.system.common.util.ValidateUtil;
import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Slf4j
@ControllerAdvice
public class CustomExceptionHandler {

    private final MessageSource messageSource;

    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<ApiResponse>> handleValidationExceptions(WebExchangeBindException ex) {
        return Mono.just(ex)
                .flatMap(this::getResponse)
                .flatMap(apiResponse -> {
                    String errors = ex.getBindingResult().getAllErrors().stream().findFirst().map(ObjectError::getDefaultMessage).orElse(MessageKeyConstants.INTERNAL_SERVER_ERROR);
                    log.error("handleValidationExceptions :: {}", errors);
                    return CommonUtils.failureBadRequestMessage(errors, messageSource, apiResponse);
                })
                .flatMap(apiResponse -> Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiResponse)));
    }

    @ExceptionHandler(CustomException.class)
    public Mono<ResponseEntity<ApiResponse>> handleCustomExceptions(CustomException ex) {
        return normalMessageException(ex, ex.getMessage());
    }

    private List<String> extractDuplicateConfigurationNames(String message) {
        if (message == null || !message.contains(":")) {
            return Collections.emptyList();
        }

        String[] parts = message.split(":");
        if (parts.length < 2) {
            return Collections.emptyList();
        }

        return Arrays.stream(parts[1].split(","))
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .collect(Collectors.toList());
    }


    private Mono<ResponseEntity<ApiResponse>> normalMessageException(Exception ex, String message) {
        return Mono.just(ex)
                .flatMap(this::getResponse)
                .flatMap(apiResponse -> CommonUtils.failureCustomExceptionMessage(message, apiResponse))
                .flatMap(apiResponse -> Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiResponse)));
    }
    @ExceptionHandler(BadRequestException.class)
    public Mono<ResponseEntity<ApiResponse>> handleBadRequestExceptions(BadRequestException ex) {
        return Mono.just(ex)
                .flatMap(this::getResponse)
                .flatMap(apiResponse -> CommonUtils.failureBadRequestMessage(ex.getMessage(), messageSource, apiResponse))
                .flatMap(apiResponse -> Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiResponse)));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public Mono<ResponseEntity<ApiResponse>> handleResourceNotFoundExceptions(ResourceNotFoundException ex) {
        return Mono.just(ex)
                .flatMap(this::getResponse)
                .flatMap(apiResponse -> CommonUtils.failureResourceNotFoundMessage(ex.getMessage(), messageSource, apiResponse))
                .flatMap(apiResponse -> Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiResponse)));
    }

    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<ApiResponse>> handleExceptions(Exception ex) {
        return Mono.just(ex)
                .flatMap(this::getResponse)
                .flatMap(apiResponse -> CommonUtils.failureInternalServerErrorMessage(MessageKeyConstants.INTERNAL_SERVER_ERROR, messageSource, apiResponse))
                .flatMap(apiResponse -> Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(apiResponse)));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Mono<ApiResponse> handleMaxUploadSizeException(Exception ex) {
        log.error(ex.getMessage());
        ApiResponse errorResponse = CommonUtils.buildFailureResponse(MessageKeyConstants.FILE_SIZE_EXCEEDS_LIMIT, messageSource, HttpStatus.INTERNAL_SERVER_ERROR, new ApiResponse());
        return Mono.just(errorResponse);
    }

    private Mono<ApiResponse> getResponse(Exception ex) {
        return Mono.just(ex.getStackTrace())
                .map(stackTraceElements -> Arrays.stream(stackTraceElements)
                        .filter(s -> s.getClassName().toUpperCase().contains("service.impl".toUpperCase()))
                        .findFirst().orElse(new StackTraceElement("", "", "", 0)))
                .doOnNext(st -> {
                    if (!ValidateUtil.isNullEmpty(ex.getCause())) log.error(ex.getCause().getMessage());
                    log.error("{} :: {} - {} - line Number {} ", ex.getMessage(), st.getFileName(), st.getMethodName(), st.getLineNumber());
                }).flatMap(st -> Mono.just(new ApiResponse()).doOnNext(apiResponse -> apiResponse.setStatus(Boolean.FALSE)));
    }

    @ExceptionHandler(FileTypeNotSupportException.class)
    public Mono<ResponseEntity<ApiGetResponse>> handleDuplicateConfigurationNamesExceptions(FileTypeNotSupportException ex) {
        ApiGetResponse response = new ApiGetResponse();
        response.setMessage(ex.getMessage());
        response.setStatus(false);
        response.setStatusCode(String.valueOf(HttpStatus.BAD_REQUEST.value()));

        String message = ex.getMessage();
        List<String> duplicateSequences = extractFileNames(message);

        response.setResult(duplicateSequences);
        response.setTotalElements(duplicateSequences.size());

        return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response));
    }

    private List<String> extractFileNames(String message) {
        if (message == null || !message.contains(":")) {
            return Collections.emptyList();
        }

        String[] parts = message.split(":");
        if (parts.length < 2) {
            return Collections.emptyList();
        }

        return Arrays.stream(parts[1].split(","))
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .collect(Collectors.toList());
    }

}
