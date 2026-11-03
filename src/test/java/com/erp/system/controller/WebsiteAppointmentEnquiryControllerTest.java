package com.erp.system.controller;

import com.erp.system.exception.CustomExceptionHandler;
import com.erp.system.payload.request.UpdateEnquiryStatusRequest;
import com.erp.system.payload.request.UpdateWhatsAppStatusRequest;
import com.erp.system.payload.request.WebsiteAppointmentEnquiryRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.WebsiteAppointmentEnquiryResponse;
import com.erp.system.service.website.WebsiteAppointmentEnquiryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.server.WebFilter;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith(MockitoExtension.class)
public class WebsiteAppointmentEnquiryControllerTest {

    @Mock
    private WebsiteAppointmentEnquiryService enquiryService;

    @Mock
    private MessageSource messageSource;

    @InjectMocks
    private WebsiteAppointmentEnquiryController controller;

    private WebTestClient unauthenticatedClient;
    private WebTestClient authenticatedClient;

    private UUID enquiryId;
    private WebsiteAppointmentEnquiryResponse sampleResponse;

    @BeforeEach
    public void setup() {
        enquiryId = UUID.randomUUID();
        sampleResponse = WebsiteAppointmentEnquiryResponse.builder()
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

        CustomExceptionHandler exceptionHandler = new CustomExceptionHandler(messageSource);

        unauthenticatedClient = WebTestClient.bindToController(controller)
                .controllerAdvice(exceptionHandler)
                .build();

        WebFilter authFilter = (exchange, chain) -> {
            SecurityContext context = new SecurityContextImpl(
                    new UsernamePasswordAuthenticationToken(
                            "admin@hospital.com",
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
                    )
            );
            return chain.filter(exchange)
                    .contextWrite(ReactiveSecurityContextHolder.withSecurityContext(Mono.just(context)));
        };

        authenticatedClient = WebTestClient.bindToController(controller)
                .webFilter(authFilter)
                .controllerAdvice(exceptionHandler)
                .build();

        Mockito.lenient().when(messageSource.getMessage(any(), any(), any(), any(Locale.class)))
                .thenReturn("Success");
    }

    @Test
    void testCreateEnquiry_Public_Success() {
        WebsiteAppointmentEnquiryRequest request = WebsiteAppointmentEnquiryRequest.builder()
                .name("Priya")
                .phoneNumber("9876543210")
                .appointmentDate(LocalDate.of(2026, 11, 5))
                .preferredTime("MORNING")
                .service("NATUROPATHY")
                .message("Interested in naturopathy consultation")
                .build();

        ApiGetResponse serviceResponse = new ApiGetResponse();
        serviceResponse.setResult(sampleResponse);

        Mockito.when(enquiryService.createEnquiry(any(WebsiteAppointmentEnquiryRequest.class)))
                .thenReturn(Mono.just(serviceResponse));

        unauthenticatedClient.post()
                .uri("/api/v1/website/enquiries")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.status").isEqualTo(true)
                .jsonPath("$.result.name").isEqualTo("Priya")
                .jsonPath("$.result.phoneNumber").isEqualTo("9876543210")
                .jsonPath("$.result.source").isEqualTo("WEBSITE")
                .jsonPath("$.result.status").isEqualTo("NEW")
                .jsonPath("$.result.whatsappStatus").isEqualTo("NOT_VERIFIED");
    }

    @Test
    void testCreateEnquiry_ValidationFailure() {
        WebsiteAppointmentEnquiryRequest invalidRequest = WebsiteAppointmentEnquiryRequest.builder()
                .name("") // blank name
                .phoneNumber("")
                .build();

        unauthenticatedClient.post()
                .uri("/api/v1/website/enquiries")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(invalidRequest)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void testGetAllEnquiries_Unauthenticated_ReturnsUnauthorized() {
        unauthenticatedClient.get()
                .uri("/api/v1/website/enquiries?page=0&size=10")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void testGetAllEnquiries_Authenticated_Success() {
        ApiGetResponse serviceResponse = new ApiGetResponse();
        serviceResponse.setResult(List.of(sampleResponse));
        serviceResponse.setTotalElements(1L);
        serviceResponse.setNoOfElements(1);
        serviceResponse.setNoOfPages(1);

        Mockito.when(enquiryService.getAllEnquiries(0, 10, null, null))
                .thenReturn(Mono.just(serviceResponse));

        authenticatedClient.get()
                .uri("/api/v1/website/enquiries?page=0&size=10")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo(true)
                .jsonPath("$.totalElements").isEqualTo(1);
    }

    @Test
    void testGetEnquiryById_Unauthenticated_ReturnsUnauthorized() {
        unauthenticatedClient.get()
                .uri("/api/v1/website/enquiries/" + enquiryId)
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void testGetEnquiryById_Authenticated_Success() {
        ApiGetResponse serviceResponse = new ApiGetResponse();
        serviceResponse.setResult(sampleResponse);

        Mockito.when(enquiryService.getEnquiryById(enquiryId))
                .thenReturn(Mono.just(serviceResponse));

        authenticatedClient.get()
                .uri("/api/v1/website/enquiries/" + enquiryId)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo(true)
                .jsonPath("$.result.id").isEqualTo(enquiryId.toString());
    }

    @Test
    void testUpdateStatus_Unauthenticated_ReturnsUnauthorized() {
        UpdateEnquiryStatusRequest request = UpdateEnquiryStatusRequest.builder()
                .status("CONTACTED")
                .build();

        unauthenticatedClient.put()
                .uri("/api/v1/website/enquiries/" + enquiryId + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void testUpdateStatus_Authenticated_Success() {
        UpdateEnquiryStatusRequest request = UpdateEnquiryStatusRequest.builder()
                .status("CONTACTED")
                .build();

        WebsiteAppointmentEnquiryResponse updatedResponse = WebsiteAppointmentEnquiryResponse.builder()
                .id(enquiryId)
                .name("Priya")
                .phoneNumber("9876543210")
                .status("CONTACTED")
                .build();

        ApiGetResponse serviceResponse = new ApiGetResponse();
        serviceResponse.setResult(updatedResponse);

        Mockito.when(enquiryService.updateEnquiryStatus(eq(enquiryId), any(UpdateEnquiryStatusRequest.class)))
                .thenReturn(Mono.just(serviceResponse));

        authenticatedClient.put()
                .uri("/api/v1/website/enquiries/" + enquiryId + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo(true)
                .jsonPath("$.result.status").isEqualTo("CONTACTED");
    }

    @Test
    void testUpdateWhatsAppStatus_Unauthenticated_ReturnsUnauthorized() {
        UpdateWhatsAppStatusRequest request = UpdateWhatsAppStatusRequest.builder()
                .whatsappStatus("MESSAGE_RECEIVED")
                .build();

        unauthenticatedClient.put()
                .uri("/api/v1/website/enquiries/" + enquiryId + "/whatsapp-status")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void testUpdateWhatsAppStatus_Authenticated_Success() {
        UpdateWhatsAppStatusRequest request = UpdateWhatsAppStatusRequest.builder()
                .whatsappStatus("MESSAGE_RECEIVED")
                .build();

        WebsiteAppointmentEnquiryResponse updatedResponse = WebsiteAppointmentEnquiryResponse.builder()
                .id(enquiryId)
                .name("Priya")
                .phoneNumber("9876543210")
                .whatsappStatus("MESSAGE_RECEIVED")
                .build();

        ApiGetResponse serviceResponse = new ApiGetResponse();
        serviceResponse.setResult(updatedResponse);

        Mockito.when(enquiryService.updateWhatsAppStatus(eq(enquiryId), any(UpdateWhatsAppStatusRequest.class)))
                .thenReturn(Mono.just(serviceResponse));

        authenticatedClient.put()
                .uri("/api/v1/website/enquiries/" + enquiryId + "/whatsapp-status")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo(true)
                .jsonPath("$.result.whatsappStatus").isEqualTo("MESSAGE_RECEIVED");
    }
}
