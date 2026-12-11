package com.erp.system.service.website.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.BadRequestException;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.payload.request.UpdateEnquiryStatusRequest;
import com.erp.system.payload.request.UpdateWhatsAppStatusRequest;
import com.erp.system.payload.request.WebsiteAppointmentEnquiryRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.WebsiteAppointmentEnquiryResponse;
import com.erp.system.persistence.custom.repository.WebsiteAppointmentEnquiryCustomRepository;
import com.erp.system.persistence.entity.WebsiteAppointmentEnquiry;
import com.erp.system.persistence.repository.WebsiteAppointmentEnquiryRepository;
import com.erp.system.service.website.WebsiteAppointmentEnquiryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebsiteAppointmentEnquiryServiceImpl implements WebsiteAppointmentEnquiryService {

    private static final String DEFAULT_SOURCE = "WEBSITE";
    private static final String DEFAULT_STATUS = "NEW";
    private static final String DEFAULT_WHATSAPP_STATUS = "NOT_VERIFIED";

    private static final Set<String> ALLOWED_STATUSES = Set.of(
            "NEW",
            "CONTACTED",
            "CONFIRMED",
            "CANCELLED"
    );

    private final WebsiteAppointmentEnquiryRepository enquiryRepository;
    private final WebsiteAppointmentEnquiryCustomRepository enquiryCustomRepository;

    @Override
    @Transactional
    public Mono<ApiGetResponse> createEnquiry(WebsiteAppointmentEnquiryRequest request) {
        LocalDateTime now = LocalDateTime.now();

        WebsiteAppointmentEnquiry entity = WebsiteAppointmentEnquiry.builder()
                .id(UUID.randomUUID())
                .name(request.getName().trim())
                .phoneNumber(request.getPhoneNumber().trim())
                .appointmentDate(request.getAppointmentDate())
                .preferredTime(request.getPreferredTime().trim())
                .service(request.getService().trim())
                .message(request.getMessage() != null ? request.getMessage().trim() : null)
                .source(DEFAULT_SOURCE)
                .status(DEFAULT_STATUS)
                .whatsappStatus(DEFAULT_WHATSAPP_STATUS)
                .createdAt(now)
                .updatedAt(now)
                .isNew(true)
                .build();

        return enquiryRepository.save(entity)
                .map(this::mapToResponse)
                .map(response -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(response);
                    return apiGetResponse;
                });
    }

    @Override
    public Mono<ApiGetResponse> getAllEnquiries(int page, int size, String status, String search) {
        return enquiryCustomRepository.getEnquiryList(search, status, page, size)
                .map(pageData -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(pageData.getContent());
                    apiGetResponse.setTotalElements(pageData.getTotalElements());
                    apiGetResponse.setNoOfElements(pageData.getNumberOfElements());
                    apiGetResponse.setNoOfPages(pageData.getTotalPages());
                    return apiGetResponse;
                });
    }

    @Override
    public Mono<ApiGetResponse> getEnquirySummary() {
        return enquiryCustomRepository.getEnquirySummary()
                .map(summary -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(summary);
                    return apiGetResponse;
                });
    }

    @Override
    public Mono<ApiGetResponse> getEnquiryById(UUID id) {
        return enquiryRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.WEBSITE_ENQUIRY_NOT_FOUND)))
                .map(this::mapToResponse)
                .map(response -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(response);
                    return apiGetResponse;
                });
    }

    @Override
    @Transactional
    public Mono<ApiGetResponse> updateEnquiryStatus(UUID id, UpdateEnquiryStatusRequest request) {
        if (request.getStatus() == null || request.getStatus().trim().isEmpty()) {
            return Mono.error(new BadRequestException("Status is required"));
        }

        String normalizedStatus = request.getStatus().trim().toUpperCase();
        if (!ALLOWED_STATUSES.contains(normalizedStatus)) {
            return Mono.error(new BadRequestException("Invalid status: " + request.getStatus()
                    + ". Allowed statuses are: " + ALLOWED_STATUSES));
        }

        return enquiryRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.WEBSITE_ENQUIRY_NOT_FOUND)))
                .flatMap(existingEnquiry -> {
                    existingEnquiry.setStatus(normalizedStatus);
                    existingEnquiry.setUpdatedAt(LocalDateTime.now());
                    return enquiryRepository.save(existingEnquiry);
                })
                .map(this::mapToResponse)
                .map(response -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(response);
                    return apiGetResponse;
                });
    }

    @Override
    @Transactional
    public Mono<ApiGetResponse> updateWhatsAppStatus(UUID id, UpdateWhatsAppStatusRequest request) {
        if (request.getWhatsappStatus() == null || request.getWhatsappStatus().trim().isEmpty()) {
            return Mono.error(new BadRequestException("WhatsApp status is required"));
        }

        String normalizedStatus = request.getWhatsappStatus().trim();

        return enquiryRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.WEBSITE_ENQUIRY_NOT_FOUND)))
                .flatMap(existingEnquiry -> {
                    existingEnquiry.setWhatsappStatus(normalizedStatus);
                    existingEnquiry.setUpdatedAt(LocalDateTime.now());
                    return enquiryRepository.save(existingEnquiry);
                })
                .map(this::mapToResponse)
                .map(response -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(response);
                    return apiGetResponse;
                });
    }

    private WebsiteAppointmentEnquiryResponse mapToResponse(WebsiteAppointmentEnquiry entity) {
        return WebsiteAppointmentEnquiryResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .phoneNumber(entity.getPhoneNumber())
                .appointmentDate(entity.getAppointmentDate())
                .preferredTime(entity.getPreferredTime())
                .service(entity.getService())
                .message(entity.getMessage())
                .source(entity.getSource())
                .status(entity.getStatus())
                .whatsappStatus(entity.getWhatsappStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
