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

import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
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
    public Mono<ResponseEntity<ErrorResponse>> handleValidationExceptions(WebExchangeBindException ex, ServerHttpRequest request) {
        String errors = ex.getBindingResult().getAllErrors().stream()
                .map(error -> {
                    try {
                        return messageSource.getMessage(error.getDefaultMessage(), null, error.getDefaultMessage(), java.util.Locale.getDefault());
                    } catch (Exception e) {
                        return error.getDefaultMessage();
                    }
                })
                .collect(Collectors.joining(", "));
        log.error("handleValidationExceptions :: {}", errors);
        ErrorResponse response = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message(errors)
                .path(request.getPath().value())
                .build();
        return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response));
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
    public Mono<ResponseEntity<ErrorResponse>> handleResourceNotFoundExceptions(ResourceNotFoundException ex, ServerHttpRequest request) {
        ErrorResponse response = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.NOT_FOUND.value())
                .error(HttpStatus.NOT_FOUND.getReasonPhrase())
                .message(ex.getMessage())
                .path(request.getPath().value())
                .build();
        return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).body(response));
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleDuplicateResourceExceptions(DuplicateResourceException ex, ServerHttpRequest request) {
        ErrorResponse response = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.CONFLICT.value())
                .error(HttpStatus.CONFLICT.getReasonPhrase())
                .message(ex.getMessage())
                .path(request.getPath().value())
                .build();
        return Mono.just(ResponseEntity.status(HttpStatus.CONFLICT).body(response));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleIllegalArgumentExceptions(IllegalArgumentException ex, ServerHttpRequest request) {
        ErrorResponse response = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message(ex.getMessage())
                .path(request.getPath().value())
                .build();
        return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleResponseStatusException(ResponseStatusException ex, ServerHttpRequest request) {
        ErrorResponse response = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(ex.getStatusCode().value())
                .error(ex.getStatusCode().toString())
                .message(ex.getReason() != null ? ex.getReason() : ex.getMessage())
                .path(request.getPath().value())
                .build();
        return Mono.just(ResponseEntity.status(ex.getStatusCode()).body(response));
    }

    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<ErrorResponse>> handleExceptions(Exception ex, ServerHttpRequest request) {
        log.error("Generic Exception occurred: ", ex);
        ErrorResponse response = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase())
                .message("An unexpected error occurred.")
                .path(request.getPath().value())
                .build();
        return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response));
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
                        .filter(s -> s.getClassName().toLowerCase().contains("service") && s.getClassName().toLowerCase().contains("impl"))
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
