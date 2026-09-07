package com.erp.system.controller;

import com.erp.system.config.SecurityConfig;
import com.erp.system.config.security.JwtAuthenticationManager;
import com.erp.system.config.security.JwtSecurityContextRepository;
import com.erp.system.config.security.OAuth2AuthenticationSuccessHandler;
import com.erp.system.exception.BadRequestException;
import com.erp.system.payload.request.ForgotPasswordRequest;
import com.erp.system.payload.request.LoginRequest;
import com.erp.system.payload.request.ResetPasswordRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.LoginResponse;
import com.erp.system.payload.response.UserResponse;
import com.erp.system.payload.enums.Role;
import com.erp.system.service.AuthService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;

import org.junit.jupiter.api.BeforeEach;

@WebFluxTest(controllers = AuthController.class)
@Import(SecurityConfig.class)
public class AuthControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtAuthenticationManager jwtAuthenticationManager;

    @MockBean
    private JwtSecurityContextRepository jwtSecurityContextRepository;

    @MockBean
    private OAuth2AuthenticationSuccessHandler oAuth2SuccessHandler;

    @MockBean
    private org.springframework.security.oauth2.client.registration.ReactiveClientRegistrationRepository clientRegistrationRepository;

    @BeforeEach
    public void setup() {
        Mockito.when(jwtSecurityContextRepository.load(any()))
                .thenReturn(Mono.empty());
    }

    @Test
    public void testLogin_Success() {
        LoginRequest request = LoginRequest.builder()
                .email("doctor@aimnaturecure.com")
                .password("Doctor@123")
                .build();

        UserResponse userResponse = UserResponse.builder()
                .id(UUID.randomUUID())
                .name("Dr. Navaneedhan")
                .email("doctor@aimnaturecure.com")
                .role("DOCTOR")
                .active(true)
                .build();

        LoginResponse response = LoginResponse.builder()
                .token("sample-jwt-token")
                .type("Bearer")
                .user(userResponse)
                .build();

        ApiGetResponse apiGetResponse = new ApiGetResponse();
        apiGetResponse.setResult(response);

        Mockito.when(authService.login(any(LoginRequest.class)))
                .thenReturn(Mono.just(apiGetResponse));

        webTestClient.post()
                .uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody(ApiResponse.class)
                .value(res -> {
                    assertNotNull(res);
                });
    }

    @Test
    public void testLogin_InvalidCredentials() {
        LoginRequest request = LoginRequest.builder()
                .email("doctor@aimnaturecure.com")
                .password("WrongPassword")
                .build();

        Mockito.when(authService.login(any(LoginRequest.class)))
                .thenReturn(Mono.error(new BadRequestException(com.erp.system.constants.MessageKeyConstants.INVALID_EMAIL_OR_PASSWORD)));

        webTestClient.post()
                .uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(false)
                .jsonPath("$.statusCode").isEqualTo("400")
                .jsonPath("$.message").isEqualTo("Invalid email or password");
    }

    @Test
    public void testForgotPassword_Success() {
        ForgotPasswordRequest request = ForgotPasswordRequest.builder()
                .email("doctor@aimnaturecure.com")
                .build();

        Mockito.when(authService.forgotPassword(any(ForgotPasswordRequest.class)))
                .thenReturn(Mono.empty());

        webTestClient.post()
                .uri("/api/v1/auth/forgot-password")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    public void testResetPassword_Success() {
        ResetPasswordRequest request = ResetPasswordRequest.builder()
                .email("doctor@aimnaturecure.com")
                .oldPassword("OldPassword@123")
                .newPassword("NewSecurePassword@123")
                .confirmPassword("NewSecurePassword@123")
                .build();


        Mockito.when(authService.resetPassword(any(ResetPasswordRequest.class)))
                .thenReturn(Mono.empty());

        webTestClient.post()
                .uri("/api/v1/auth/reset-password")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    @WithMockUser(username = "doctor@aimnaturecure.com")
    public void testGetMe_Success() {
        UserResponse userResponse = UserResponse.builder()
                .id(UUID.randomUUID())
                .name("Dr. Navaneedhan")
                .email("doctor@aimnaturecure.com")
                .role("DOCTOR")
                .active(true)
                .build();

        ApiGetResponse apiGetResponse = new ApiGetResponse();
        apiGetResponse.setResult(userResponse);

        Mockito.when(authService.getMe("doctor@aimnaturecure.com"))
                .thenReturn(Mono.just(apiGetResponse));

        webTestClient.get()
                .uri("/api/v1/auth/me/doctor@aimnaturecure.com")
                .exchange()
                .expectStatus().isOk()
                .expectBody(ApiGetResponse.class)
                .value(res -> {
                    assertNotNull(res);
                });
    }
}
