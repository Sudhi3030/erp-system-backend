package com.erp.system.service.website;

import com.erp.system.payload.request.UpdateEnquiryStatusRequest;
import com.erp.system.payload.request.UpdateWhatsAppStatusRequest;
import com.erp.system.payload.request.WebsiteAppointmentEnquiryRequest;
import com.erp.system.payload.response.ApiGetResponse;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface WebsiteAppointmentEnquiryService {

    Mono<ApiGetResponse> createEnquiry(WebsiteAppointmentEnquiryRequest request);

    Mono<ApiGetResponse> getAllEnquiries(int page, int size, String status, String search);

    Mono<ApiGetResponse> getEnquirySummary();

    Mono<ApiGetResponse> getEnquiryById(UUID id);

    Mono<ApiGetResponse> updateEnquiryStatus(UUID id, UpdateEnquiryStatusRequest request);

    Mono<ApiGetResponse> updateWhatsAppStatus(UUID id, UpdateWhatsAppStatusRequest request);
}
