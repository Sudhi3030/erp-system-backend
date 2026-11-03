package com.erp.system.service.impl;

import com.erp.system.exception.BadRequestException;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.payload.request.UpdateEnquiryStatusRequest;
import com.erp.system.payload.request.UpdateWhatsAppStatusRequest;
import com.erp.system.payload.request.WebsiteAppointmentEnquiryRequest;
import com.erp.system.payload.response.WebsiteAppointmentEnquiryResponse;
import com.erp.system.persistence.custom.repository.WebsiteAppointmentEnquiryCustomRepository;
import com.erp.system.persistence.entity.WebsiteAppointmentEnquiry;
import com.erp.system.persistence.repository.WebsiteAppointmentEnquiryRepository;
import com.erp.system.service.website.impl.WebsiteAppointmentEnquiryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WebsiteAppointmentEnquiryServiceImplTest {

    @Mock
    private WebsiteAppointmentEnquiryRepository enquiryRepository;

    @Mock
    private WebsiteAppointmentEnquiryCustomRepository enquiryCustomRepository;

    @InjectMocks
    private WebsiteAppointmentEnquiryServiceImpl enquiryService;

    private UUID enquiryId;
    private WebsiteAppointmentEnquiry entity;

    @BeforeEach
    void setUp() {
        enquiryId = UUID.randomUUID();
        entity = WebsiteAppointmentEnquiry.builder()
                .id(enquiryId)
                .name("Priya")
                .phoneNumber("9876543210")
                .appointmentDate(LocalDate.of(2026, 11, 5))
                .preferredTime("MORNING")
                .service("NATUROPATHY")
                .message("Interested in naturopathy consultation")
                .source("WEBSITE")
                .status("NEW")
                .whatsappStatus("NOT_VERIFIED")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testCreateEnquiry_Success() {
        WebsiteAppointmentEnquiryRequest request = WebsiteAppointmentEnquiryRequest.builder()
                .name("Priya")
                .phoneNumber("9876543210")
                .appointmentDate(LocalDate.of(2026, 11, 5))
                .preferredTime("MORNING")
                .service("NATUROPATHY")
                .message("Interested in naturopathy consultation")
                .build();

        when(enquiryRepository.save(any(WebsiteAppointmentEnquiry.class))).thenAnswer(invocation -> {
            WebsiteAppointmentEnquiry saved = invocation.getArgument(0);
            return Mono.just(saved);
        });

        StepVerifier.create(enquiryService.createEnquiry(request))
                .assertNext(apiGetResponse -> {
                    assertNotNull(apiGetResponse.getResult());
                    WebsiteAppointmentEnquiryResponse res = (WebsiteAppointmentEnquiryResponse) apiGetResponse.getResult();
                    assertNotNull(res.getId());
                    assertEquals("Priya", res.getName());
                    assertEquals("9876543210", res.getPhoneNumber());
                    assertEquals("WEBSITE", res.getSource());
                    assertEquals("NEW", res.getStatus());
                    assertEquals("NOT_VERIFIED", res.getWhatsappStatus());
                })
                .verifyComplete();

        verify(enquiryRepository, times(1)).save(any(WebsiteAppointmentEnquiry.class));
    }

    @Test
    void testGetAllEnquiries_Success() {
        WebsiteAppointmentEnquiryResponse item = WebsiteAppointmentEnquiryResponse.builder()
                .id(enquiryId)
                .name("Priya")
                .phoneNumber("9876543210")
                .status("NEW")
                .build();

        PageImpl<WebsiteAppointmentEnquiryResponse> page = new PageImpl<>(List.of(item), PageRequest.of(0, 10), 1);
        when(enquiryCustomRepository.getEnquiryList("Priya", "NEW", 0, 10)).thenReturn(Mono.just(page));

        StepVerifier.create(enquiryService.getAllEnquiries(0, 10, "NEW", "Priya"))
                .assertNext(apiGetResponse -> {
                    assertEquals(1L, apiGetResponse.getTotalElements());
                    assertEquals(1, apiGetResponse.getNoOfElements());
                    List<?> list = (List<?>) apiGetResponse.getResult();
                    assertEquals(1, list.size());
                })
                .verifyComplete();
    }

    @Test
    void testGetEnquiryById_Success() {
        when(enquiryRepository.findById(enquiryId)).thenReturn(Mono.just(entity));

        StepVerifier.create(enquiryService.getEnquiryById(enquiryId))
                .assertNext(apiGetResponse -> {
                    assertNotNull(apiGetResponse.getResult());
                    WebsiteAppointmentEnquiryResponse res = (WebsiteAppointmentEnquiryResponse) apiGetResponse.getResult();
                    assertEquals(enquiryId, res.getId());
                    assertEquals("Priya", res.getName());
                })
                .verifyComplete();
    }

    @Test
    void testGetEnquiryById_NotFound() {
        when(enquiryRepository.findById(enquiryId)).thenReturn(Mono.empty());

        StepVerifier.create(enquiryService.getEnquiryById(enquiryId))
                .expectError(ResourceNotFoundException.class)
                .verify();
    }

    @Test
    void testUpdateEnquiryStatus_Success() {
        UpdateEnquiryStatusRequest request = UpdateEnquiryStatusRequest.builder()
                .status("CONTACTED")
                .build();

        when(enquiryRepository.findById(enquiryId)).thenReturn(Mono.just(entity));
        when(enquiryRepository.save(any(WebsiteAppointmentEnquiry.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(enquiryService.updateEnquiryStatus(enquiryId, request))
                .assertNext(apiGetResponse -> {
                    WebsiteAppointmentEnquiryResponse res = (WebsiteAppointmentEnquiryResponse) apiGetResponse.getResult();
                    assertEquals("CONTACTED", res.getStatus());
                })
                .verifyComplete();
    }

    @Test
    void testUpdateEnquiryStatus_InvalidStatus() {
        UpdateEnquiryStatusRequest request = UpdateEnquiryStatusRequest.builder()
                .status("INVALID_STATUS")
                .build();

        StepVerifier.create(enquiryService.updateEnquiryStatus(enquiryId, request))
                .expectError(BadRequestException.class)
                .verify();
    }

    @Test
    void testUpdateWhatsAppStatus_Success() {
        UpdateWhatsAppStatusRequest request = UpdateWhatsAppStatusRequest.builder()
                .whatsappStatus("MESSAGE_RECEIVED")
                .build();

        when(enquiryRepository.findById(enquiryId)).thenReturn(Mono.just(entity));
        when(enquiryRepository.save(any(WebsiteAppointmentEnquiry.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(enquiryService.updateWhatsAppStatus(enquiryId, request))
                .assertNext(apiGetResponse -> {
                    WebsiteAppointmentEnquiryResponse res = (WebsiteAppointmentEnquiryResponse) apiGetResponse.getResult();
                    assertEquals("MESSAGE_RECEIVED", res.getWhatsappStatus());
                })
                .verifyComplete();
    }

    @Test
    void testUpdateWhatsAppStatus_Blank() {
        UpdateWhatsAppStatusRequest request = UpdateWhatsAppStatusRequest.builder()
                .whatsappStatus(" ")
                .build();

        StepVerifier.create(enquiryService.updateWhatsAppStatus(enquiryId, request))
                .expectError(BadRequestException.class)
                .verify();
    }
}
