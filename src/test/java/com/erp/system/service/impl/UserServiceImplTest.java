package com.erp.system.service.impl;

import com.erp.system.exception.BadRequestException;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.mapper.UserMapper;
import com.erp.system.payload.request.CreateUserRequest;
import com.erp.system.payload.request.UpdateUserRequest;
import com.erp.system.payload.response.UserResponse;
import com.erp.system.persistence.entity.RolesEntity;
import com.erp.system.persistence.entity.UserEntity;
import com.erp.system.persistence.repository.RolesRepository;
import com.erp.system.persistence.repository.UserRepository;
import com.erp.system.service.emailService.MailService;
import com.erp.system.service.user.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private com.erp.system.persistence.repository.DoctorRepository doctorRepository;

    @Mock
    private RolesRepository rolesRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserMapper userMapper;

    @Mock
    private MailService mailService;

    @InjectMocks
    private UserServiceImpl userService;

    private UUID roleId;
    private RolesEntity roleEntity;

    @BeforeEach
    void setUp() {
        roleId = UUID.randomUUID();
        roleEntity = RolesEntity.builder()
                .uuid(roleId)
                .roleName("DOCTOR")
                .description("Doctor Role")
                .build();
    }

    @Test
    void testCreateUser_WithRoleId_Success() {
        CreateUserRequest request = CreateUserRequest.builder()
                .name("Dr. Smith")
                .email("smith@example.com")
                .phone("1234567890")
                .password("Password@123")
                .roleId(roleId)
                .build();

        UserEntity userEntity = new UserEntity();
        userEntity.setId(UUID.randomUUID());
        userEntity.setName("Dr. Smith");
        userEntity.setEmail("smith@example.com");

        when(userRepository.existsByEmail("smith@example.com")).thenReturn(Mono.just(false));
        when(rolesRepository.findById(roleId)).thenReturn(Mono.just(roleEntity));
        when(userMapper.toEntity(request)).thenReturn(userEntity);
        when(passwordEncoder.encode("Password@123")).thenReturn("encodedPassword");
        when(userRepository.save(any(UserEntity.class))).thenAnswer(i -> Mono.just(i.getArgument(0)));
        when(mailService.sendUserWelcomeEmail(eq("smith@example.com"), eq("Dr. Smith"), eq("DOCTOR"), eq("Password@123")))
                .thenReturn(Mono.empty());

        StepVerifier.create(userService.createUser(request))
                .expectNextMatches(apiResponse -> apiResponse != null)
                .verifyComplete();

        verify(userRepository).save(any(UserEntity.class));
        verify(mailService).sendUserWelcomeEmail(eq("smith@example.com"), eq("Dr. Smith"), eq("DOCTOR"), eq("Password@123"));
    }

    @Test
    void testCreateUser_WithRoleName_Success() {
        CreateUserRequest request = CreateUserRequest.builder()
                .name("Admin User")
                .email("admin@example.com")
                .phone("1234567890")
                .password("Admin@123")
                .roleName("ADMIN")
                .build();

        RolesEntity adminRole = RolesEntity.builder()
                .uuid(UUID.randomUUID())
                .roleName("ADMIN")
                .build();

        UserEntity userEntity = new UserEntity();
        userEntity.setName("Admin User");
        userEntity.setEmail("admin@example.com");

        when(userRepository.existsByEmail("admin@example.com")).thenReturn(Mono.just(false));
        when(rolesRepository.findByRoleNameIgnoreCaseAndIsDeleteFalse("ADMIN")).thenReturn(Mono.just(adminRole));
        when(userMapper.toEntity(request)).thenReturn(userEntity);
        when(passwordEncoder.encode("Admin@123")).thenReturn("encodedPassword");
        when(userRepository.save(any(UserEntity.class))).thenAnswer(i -> Mono.just(i.getArgument(0)));
        when(mailService.sendUserWelcomeEmail(eq("admin@example.com"), eq("Admin User"), eq("ADMIN"), eq("Admin@123")))
                .thenReturn(Mono.empty());

        StepVerifier.create(userService.createUser(request))
                .expectNextCount(1)
                .verifyComplete();

        verify(userRepository).save(any(UserEntity.class));
        verify(mailService).sendUserWelcomeEmail(eq("admin@example.com"), eq("Admin User"), eq("ADMIN"), eq("Admin@123"));
    }

    @Test
    void testCreateUser_MailServiceFails_UserCreationStillSucceeds() {
        CreateUserRequest request = CreateUserRequest.builder()
                .name("Nurse Joy")
                .email("joy@example.com")
                .password("Joy@123")
                .roleName("NURSE")
                .build();

        UserEntity userEntity = new UserEntity();
        userEntity.setName("Nurse Joy");
        userEntity.setEmail("joy@example.com");

        when(userRepository.existsByEmail("joy@example.com")).thenReturn(Mono.just(false));
        when(rolesRepository.findByRoleNameIgnoreCaseAndIsDeleteFalse("NURSE")).thenReturn(Mono.empty());
        when(userMapper.toEntity(request)).thenReturn(userEntity);
        when(passwordEncoder.encode("Joy@123")).thenReturn("encodedPassword");
        when(userRepository.save(any(UserEntity.class))).thenAnswer(i -> Mono.just(i.getArgument(0)));
        when(mailService.sendUserWelcomeEmail(any(), any(), any(), any()))
                .thenReturn(Mono.error(new RuntimeException("SMTP connection refused")));

        StepVerifier.create(userService.createUser(request))
                .expectNextCount(1)
                .verifyComplete();

        verify(userRepository).save(any(UserEntity.class));
        verify(mailService).sendUserWelcomeEmail(eq("joy@example.com"), eq("Nurse Joy"), eq("NURSE"), eq("Joy@123"));
    }

    @Test
    void testCreateUser_DuplicateEmail_ThrowsBadRequest() {
        CreateUserRequest request = CreateUserRequest.builder()
                .name("Dr. Duplicate")
                .email("duplicate@example.com")
                .password("Pass@123")
                .roleName("DOCTOR")
                .build();

        when(userRepository.existsByEmail("duplicate@example.com")).thenReturn(Mono.just(true));

        StepVerifier.create(userService.createUser(request))
                .expectError(BadRequestException.class)
                .verify();

        verify(userRepository, never()).save(any());
        verify(mailService, never()).sendUserWelcomeEmail(any(), any(), any(), any());
    }

    @Test
    void testCreateUser_DeactivatedUser_ReactivatesSuccessfully() {
        CreateUserRequest request = CreateUserRequest.builder()
                .name("New Name")
                .email("deactivated@example.com")
                .phone("9999999999")
                .password("NewPass@123")
                .roleName("DOCTOR")
                .build();

        UserEntity deactivatedUser = new UserEntity();
        deactivatedUser.setId(UUID.randomUUID());
        deactivatedUser.setName("Old Name");
        deactivatedUser.setEmail("deactivated@example.com");
        deactivatedUser.setActive(false);

        RolesEntity doctorRole = RolesEntity.builder()
                .uuid(UUID.randomUUID())
                .roleName("DOCTOR")
                .build();

        when(userRepository.findByEmail("deactivated@example.com")).thenReturn(Mono.just(deactivatedUser));
        when(rolesRepository.findByRoleNameIgnoreCaseAndIsDeleteFalse("DOCTOR")).thenReturn(Mono.just(doctorRole));
        when(passwordEncoder.encode("NewPass@123")).thenReturn("encodedPassword");
        when(userRepository.save(any(UserEntity.class))).thenAnswer(i -> Mono.just(i.getArgument(0)));
        when(mailService.sendUserWelcomeEmail(eq("deactivated@example.com"), eq("New Name"), eq("DOCTOR"), eq("NewPass@123")))
                .thenReturn(Mono.empty());

        StepVerifier.create(userService.createUser(request))
                .expectNextMatches(apiResponse -> apiResponse != null)
                .verifyComplete();

        assertTrue(deactivatedUser.getActive());
        assertEquals("New Name", deactivatedUser.getName());
        assertEquals("9999999999", deactivatedUser.getPhone());
        verify(userRepository).save(deactivatedUser);
        verify(mailService).sendUserWelcomeEmail(eq("deactivated@example.com"), eq("New Name"), eq("DOCTOR"), eq("NewPass@123"));
    }

    @Test
    void testCreateUser_NoRoleProvided_ThrowsBadRequest() {
        CreateUserRequest request = CreateUserRequest.builder()
                .name("No Role User")
                .email("norole@example.com")
                .password("Pass@123")
                .build();

        when(userRepository.existsByEmail("norole@example.com")).thenReturn(Mono.just(false));

        StepVerifier.create(userService.createUser(request))
                .expectError(BadRequestException.class)
                .verify();

        verify(userRepository, never()).save(any());
    }

    @Test
    void testGetAllUsers_ReturnsUsers() {
        UserEntity user1 = new UserEntity();
        user1.setId(UUID.randomUUID());
        user1.setEmail("user1@example.com");

        UserResponse userResponse1 = UserResponse.builder()
                .id(user1.getId())
                .email(user1.getEmail())
                .build();

        when(userRepository.findAll()).thenReturn(Flux.just(user1));
        when(userMapper.toResponse(user1)).thenReturn(userResponse1);

        StepVerifier.create(userService.getAllUsers())
                .assertNext(apiGetResponse -> {
                    assertNotNull(apiGetResponse);
                    assertNotNull(apiGetResponse.getResult());
                })
                .verifyComplete();
    }

    @Test
    void testGetUserById_Success() {
        UUID userId = UUID.randomUUID();
        UserEntity user = new UserEntity();
        user.setId(userId);
        user.setEmail("user@example.com");

        UserResponse userResponse = UserResponse.builder()
                .id(userId)
                .email("user@example.com")
                .build();

        when(userRepository.findById(userId)).thenReturn(Mono.just(user));
        when(userMapper.toResponse(user)).thenReturn(userResponse);

        StepVerifier.create(userService.getUserById(userId))
                .assertNext(apiGetResponse -> {
                    assertNotNull(apiGetResponse);
                    assertEquals(userResponse, apiGetResponse.getResult());
                })
                .verifyComplete();
    }

    @Test
    void testGetUserById_NotFound() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Mono.empty());

        StepVerifier.create(userService.getUserById(userId))
                .expectError(ResourceNotFoundException.class)
                .verify();
    }

    @Test
    void testUpdateUser_Success() {
        UUID userId = UUID.randomUUID();
        UpdateUserRequest request = UpdateUserRequest.builder()
                .uuid(userId)
                .name("Updated Name")
                .email("updated@example.com")
                .roleId(roleId)
                .roleName("DOCTOR")
                .build();

        UserEntity existingUser = new UserEntity();
        existingUser.setId(userId);
        existingUser.setEmail("updated@example.com");

        when(userRepository.findById(userId)).thenReturn(Mono.just(existingUser));
        when(userRepository.save(any(UserEntity.class))).thenAnswer(i -> Mono.just(i.getArgument(0)));

        StepVerifier.create(userService.updateUser(request))
                .expectNextCount(1)
                .verifyComplete();

        verify(userMapper).updateEntityFromRequest(request, existingUser);
        verify(userRepository).save(existingUser);
    }

    @Test
    void testUpdateStatus_Success() {
        UUID userId = UUID.randomUUID();
        UserEntity existingUser = new UserEntity();
        existingUser.setId(userId);
        existingUser.setActive(true);

        when(userRepository.findById(userId)).thenReturn(Mono.just(existingUser));
        when(userRepository.save(any(UserEntity.class))).thenAnswer(i -> Mono.just(i.getArgument(0)));

        StepVerifier.create(userService.updateStatus(userId, false))
                .expectNextCount(1)
                .verifyComplete();

        assertFalse(existingUser.getActive());
        verify(userRepository).save(existingUser);
    }

    @Test
    void testDeleteUser_Success() {
        UUID userId = UUID.randomUUID();
        UserEntity existingUser = new UserEntity();
        existingUser.setId(userId);

        when(userRepository.findById(userId)).thenReturn(Mono.just(existingUser));
        when(userRepository.delete(existingUser)).thenReturn(Mono.empty());

        StepVerifier.create(userService.deleteUser(userId))
                .expectNextCount(1)
                .verifyComplete();

        verify(userRepository).delete(existingUser);
    }
}
