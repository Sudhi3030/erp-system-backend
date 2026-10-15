package com.erp.system.controller;

import com.erp.system.config.SecurityConfig;
import com.erp.system.exception.DuplicateResourceException;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.payload.request.CreateUserRequest;
import com.erp.system.payload.request.UpdateUserRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.UserResponse;
import com.erp.system.payload.enums.Role;
import com.erp.system.service.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;

@WebFluxTest(controllers = UserController.class)
@Import(SecurityConfig.class)
@WithMockUser(username = "doctor@aimnaturecure.com", roles = "DOCTOR")
public class UserControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private UserService userService;

    @MockBean
    private com.erp.system.config.security.JwtAuthenticationManager jwtAuthenticationManager;

    @MockBean
    private com.erp.system.config.security.JwtSecurityContextRepository jwtSecurityContextRepository;

    @MockBean
    private com.erp.system.config.security.OAuth2AuthenticationSuccessHandler oAuth2SuccessHandler;

    @MockBean
    private org.springframework.security.oauth2.client.registration.ReactiveClientRegistrationRepository clientRegistrationRepository;

    @BeforeEach
    public void setup() {
        Mockito.when(jwtSecurityContextRepository.load(any()))
                .thenReturn(Mono.empty());
    }

    @Test
    public void testCreateUser_Success() {
        UUID roleId = UUID.randomUUID();
        CreateUserRequest request = CreateUserRequest.builder()
                .name("Dr. Navaneedhan")
                .email("doctor@aimnaturecure.com")
                .phone("9876543210")
                .password("Doctor@123")
                .roleId(roleId)
                .roleName("DOCTOR")
                .role(Role.DOCTOR)
                .photo(null)
                .build();

        Mockito.when(userService.createUser(any(CreateUserRequest.class)))
                .thenReturn(Mono.just(new ApiResponse()));

        webTestClient.post()
                .uri("/api/v1/users/create")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody(ApiResponse.class)
                .value(res -> {
                    assertNotNull(res);
                    Mockito.verify(userService).createUser(any(CreateUserRequest.class));
                });
    }

    @Test
    public void testCreateUser_DuplicateEmail() {
        CreateUserRequest request = CreateUserRequest.builder()
                .name("Dr. Navaneedhan")
                .email("doctor@aimnaturecure.com")
                .phone("9876543210")
                .password("Doctor@123")
                .roleName("DOCTOR")
                .photo(null)
                .build();

        Mockito.when(userService.createUser(any(CreateUserRequest.class)))
                .thenReturn(Mono.error(new DuplicateResourceException("User with email doctor@aimnaturecure.com already exists")));

        webTestClient.post()
                .uri("/api/v1/users/create")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.CONFLICT)
                .expectBody()
                .jsonPath("$.status").isEqualTo(409)
                .jsonPath("$.error").isEqualTo("Conflict")
                .jsonPath("$.message").isEqualTo("User with email doctor@aimnaturecure.com already exists")
                .jsonPath("$.path").isEqualTo("/api/v1/users/create");
    }

    @Test
    public void testCreateUser_ValidationFailure() {
        CreateUserRequest request = CreateUserRequest.builder()
                .name("") // Blank name
                .email("invalid-email") // Invalid email
                .phone("9876543210")
                .password("") // Blank password
                .build();

        webTestClient.post()
                .uri("/api/v1/users/create")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.error").isEqualTo("Bad Request")
                .jsonPath("$.message").isNotEmpty();
    }

    @Test
    public void testGetUsers_ReturnUsers() {
        UUID roleId = UUID.randomUUID();
        UserResponse user1 = UserResponse.builder()
                .id(UUID.randomUUID())
                .name("Dr. Navaneedhan")
                .email("doctor@aimnaturecure.com")
                .roleId(roleId)
                .roleName("DOCTOR")
                .role("DOCTOR")
                .active(true)
                .build();

        ApiGetResponse response = new ApiGetResponse();
        response.setResult(List.of(user1));

        Mockito.when(userService.getAllUsers()).thenReturn(Mono.just(response));

        webTestClient.get()
                .uri("/api/v1/users")
                .exchange()
                .expectStatus().isOk()
                .expectBody(ApiGetResponse.class)
                .value(res -> {
                    assertNotNull(res.getResult());
                });
    }

    @Test
    public void testGetUsers_EmptyList() {
        Mockito.when(userService.getAllUsers()).thenReturn(Mono.just(new ApiGetResponse()));

        webTestClient.get()
                .uri("/api/v1/users")
                .exchange()
                .expectStatus().isOk()
                .expectBody(ApiGetResponse.class)
                .value(res -> {
                    // Result can be empty or null
                });
    }

    @Test
    public void testGetUser_ExistingUser() {
        UUID id = UUID.randomUUID();
        UUID roleId = UUID.randomUUID();
        UserResponse user = UserResponse.builder()
                .id(id)
                .name("Dr. Navaneedhan")
                .email("doctor@aimnaturecure.com")
                .roleId(roleId)
                .roleName("DOCTOR")
                .role("DOCTOR")
                .active(true)
                .build();

        ApiGetResponse response = new ApiGetResponse();
        response.setResult(user);

        Mockito.when(userService.getUserById(id)).thenReturn(Mono.just(response));

        webTestClient.get()
                .uri("/api/v1/users/" + id)
                .exchange()
                .expectStatus().isOk()
                .expectBody(ApiGetResponse.class)
                .value(res -> {
                    assertNotNull(res.getResult());
                });
    }

    @Test
    public void testGetUser_NonExistingUser() {
        UUID id = UUID.randomUUID();
        Mockito.when(userService.getUserById(id))
                .thenReturn(Mono.error(new ResourceNotFoundException("User not found with id: " + id)));

        webTestClient.get()
                .uri("/api/v1/users/" + id)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.error").isEqualTo("Not Found")
                .jsonPath("$.message").isEqualTo("User not found with id: " + id);
    }

    @Test
    public void testUpdateUser_Success() {
        UUID id = UUID.randomUUID();
        UUID roleId = UUID.randomUUID();
        UpdateUserRequest request = UpdateUserRequest.builder()
                .uuid(id)
                .name("Dr. Updated")
                .email("updated@aimnaturecure.com")
                .phone("9876543210")
                .roleId(roleId)
                .roleName("DOCTOR")
                .role(Role.DOCTOR)
                .photo(null)
                .build();

        Mockito.when(userService.updateUser(any(UpdateUserRequest.class)))
                .thenReturn(Mono.just(new ApiResponse()));

        webTestClient.put()
                .uri("/api/v1/users/update")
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
    public void testUpdateUser_NonExistingUser() {
        UpdateUserRequest request = UpdateUserRequest.builder()
                .uuid(UUID.randomUUID())
                .name("Dr. Updated")
                .email("updated@aimnaturecure.com")
                .phone("9876543210")
                .roleName("DOCTOR")
                .photo(null)
                .build();

        Mockito.when(userService.updateUser(any(UpdateUserRequest.class)))
                .thenReturn(Mono.error(new ResourceNotFoundException("User not found with id: " + request.getUuid())));

        webTestClient.put()
                .uri("/api/v1/users/update")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.message").isEqualTo("User not found with id: " + request.getUuid());
    }

    @Test
    public void testUpdateUser_DuplicateEmail() {
        UpdateUserRequest request = UpdateUserRequest.builder()
                .uuid(UUID.randomUUID())
                .name("Dr. Updated")
                .email("duplicate@aimnaturecure.com")
                .phone("9876543210")
                .roleName("DOCTOR")
                .photo(null)
                .build();

        Mockito.when(userService.updateUser(any(UpdateUserRequest.class)))
                .thenReturn(Mono.error(new DuplicateResourceException("User with email duplicate@aimnaturecure.com already exists")));

        webTestClient.put()
                .uri("/api/v1/users/update")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.CONFLICT)
                .expectBody()
                .jsonPath("$.status").isEqualTo(409)
                .jsonPath("$.message").isEqualTo("User with email duplicate@aimnaturecure.com already exists");
    }

    @Test
    public void testStatus_Deactivate() {
        UUID id = UUID.randomUUID();
        Mockito.when(userService.updateStatus(id, false)).thenReturn(Mono.just(new ApiResponse()));

        webTestClient.patch()
                .uri("/api/v1/users/update/status/" + id + "/false")
                .exchange()
                .expectStatus().isOk()
                .expectBody(ApiResponse.class)
                .value(res -> {
                    assertNotNull(res);
                });
    }

    @Test
    public void testDelete_Success() {
        UUID id = UUID.randomUUID();
        Mockito.when(userService.deleteUser(id)).thenReturn(Mono.just(new ApiResponse()));

        webTestClient.delete()
                .uri("/api/v1/users/" + id)
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    public void testDelete_NonExistingUser() {
        UUID id = UUID.randomUUID();
        Mockito.when(userService.deleteUser(id))
                .thenReturn(Mono.error(new ResourceNotFoundException("User not found with id: " + id)));

        webTestClient.delete()
                .uri("/api/v1/users/" + id)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.message").isEqualTo("User not found with id: " + id);
    }
}
