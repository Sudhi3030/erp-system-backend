package com.erp.system.service.auth.impl;

import com.erp.system.common.util.JwtUtil;
import com.erp.system.exception.BadRequestException;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.mapper.UserMapper;
import com.erp.system.payload.request.ForgotPasswordRequest;
import com.erp.system.payload.request.LoginRequest;
import com.erp.system.payload.request.ResetPasswordRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.LoginResponse;
import com.erp.system.payload.response.UserResponse;
import com.erp.system.persistence.entity.RolesEntity;
import com.erp.system.persistence.repository.RolesRepository;
import com.erp.system.persistence.repository.UserRepository;
import com.erp.system.service.auth.AuthService;
import com.erp.system.service.emailService.MailService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

import com.erp.system.constants.MessageKeyConstants;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final com.erp.system.persistence.repository.DoctorRepository doctorRepository;
    private final RolesRepository rolesRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;
    private final MailService mailService;

    @Override
    public Mono<ApiGetResponse> login(LoginRequest request) {
        return userRepository.findByEmail(request.getEmail())
                .switchIfEmpty(Mono.error(new BadRequestException(MessageKeyConstants.INVALID_EMAIL_OR_PASSWORD)))
                .flatMap(user -> {
                    if (!user.getActive()) {
                        return Mono.error(new BadRequestException(MessageKeyConstants.USER_ACCOUNT_IS_INACTIVE));
                    }
                    if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                        return Mono.error(new BadRequestException(MessageKeyConstants.INVALID_EMAIL_OR_PASSWORD));
                    }
                    Mono<String> roleNameMono = user.getRoleId() != null
                            ? rolesRepository.findById(user.getRoleId())
                                    .map(RolesEntity::getRoleName)
                                    .defaultIfEmpty("USER")
                            : Mono.just("USER");

                    return roleNameMono.flatMap(roleName -> {
                        String token = jwtUtil.generateToken(user.getEmail(), roleName);
                        UserResponse userResponse = userMapper.toResponse(user);
                        userResponse.setRoleName(roleName);
                        userResponse.setRole(roleName);
                        LoginResponse response = LoginResponse.builder()
                                .token(token)
                                .type("Bearer")
                                .user(userResponse)
                                .build();
                        ApiGetResponse apiGetResponse = new ApiGetResponse();
                        apiGetResponse.setResult(response);
                        return Mono.just(apiGetResponse);
                    });
                });
    }

    @Override
    public Mono<ApiResponse> forgotPassword(ForgotPasswordRequest request) {
        return userRepository.findByEmail(request.getEmail())
                .flatMap(user -> {
                    String token = UUID.randomUUID().toString();
                    user.setResetToken(token);
                    user.setResetTokenExpiry(LocalDateTime.now().plusMinutes(15));
                    return userRepository.save(user)
                            .flatMap(savedUser -> mailService.sendPasswordResetEmail(savedUser.getEmail(), token));
                })
                .thenReturn(new ApiResponse()); // Return success even if user not found to avoid user enumeration vulnerability
    }

    @Override
    public Mono<ApiResponse> resetPassword(ResetPasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            return Mono.error(new BadRequestException(MessageKeyConstants.PASSWORDS_DO_NOT_MATCH));
        }
        return userRepository.findByEmail(request.getEmail())
                .switchIfEmpty(Mono.error(new BadRequestException(MessageKeyConstants.USER_NOT_FOUND)))
                .flatMap(user -> {
                    if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
                        return Mono.error(new BadRequestException(MessageKeyConstants.OLD_PASSWORD_INCORRECT));
                    }
                    user.setPassword(passwordEncoder.encode(request.getNewPassword()));
                    user.setResetToken(null);
                    user.setResetTokenExpiry(null);
                    return userRepository.save(user);
                })
                .thenReturn(new ApiResponse());
    }


    @Override
    public Mono<ApiGetResponse> getMe(String email) {
        return userRepository.findByEmail(email)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.USER_NOT_FOUND)))
                .flatMap(user -> {
                    UserResponse userResponse = userMapper.toResponse(user);
                    
                    reactor.core.publisher.Mono<UserResponse> enrichedResponse = reactor.core.publisher.Mono.just(userResponse);
                    
                    if (user.getRoleId() != null) {
                        enrichedResponse = rolesRepository.findById(user.getRoleId())
                                .map(com.erp.system.persistence.entity.RolesEntity::getRoleName)
                                .defaultIfEmpty("USER")
                                .flatMap(roleName -> {
                                    userResponse.setRoleName(roleName);
                                    userResponse.setRole(roleName);
                                    if ("DOCTOR".equalsIgnoreCase(roleName)) {
                                        return doctorRepository.findByUserId(user.getId())
                                                .map(doctor -> {
                                                    userResponse.setAddress(doctor.getAddress1());
                                                    userResponse.setSpeciality(doctor.getSpeciality());
                                                    userResponse.setAbout(doctor.getAbout());
                                                    return userResponse;
                                                })
                                                .defaultIfEmpty(userResponse);
                                    }
                                    return reactor.core.publisher.Mono.just(userResponse);
                                });
                    }
                    
                    return enrichedResponse.map(resp -> {
                        ApiGetResponse apiGetResponse = new ApiGetResponse();
                        apiGetResponse.setResult(resp);
                        return apiGetResponse;
                    });
                });
    }
}
