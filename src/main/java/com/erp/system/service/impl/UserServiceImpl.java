package com.erp.system.service.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.BadRequestException;
import com.erp.system.exception.DuplicateResourceException;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.mapper.UserMapper;
import com.erp.system.payload.request.CreateUserRequest;
import com.erp.system.payload.request.UpdateUserRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.UserResponse;
import com.erp.system.persistence.entity.User;
import com.erp.system.persistence.repository.UserRepository;
import com.erp.system.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    public Mono<ApiResponse> createUser(CreateUserRequest request) {
        return userRepository.existsByEmail(request.getEmail())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new BadRequestException(MessageKeyConstants.USER_NOT_FOUND));
                    }
                    User user = userMapper.toEntity(request);
                    user.setPassword(passwordEncoder.encode(request.getPassword()));
                    user.setActive(true);
                    user.setCreatedAt(LocalDateTime.now());
                    user.setUpdatedAt(LocalDateTime.now());
                    return userRepository.save(user);
                })
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiResponse> updateUser(UpdateUserRequest request) {
        return userRepository.findById(request.getUuid())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.USER_NOT_FOUND)))
                .flatMap(existingUser -> {
                    if (!existingUser.getEmail().equalsIgnoreCase(request.getEmail())) {
                        return userRepository.existsByEmail(request.getEmail())
                                .flatMap(exists -> {
                                    if (exists) {
                                        return Mono.error(new BadRequestException(MessageKeyConstants.USER_ALREADY_EXISTS));
                                    }
                                    return performUpdate(existingUser, request);
                                });
                    }
                    return performUpdate(existingUser, request);
                })
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiGetResponse> getAllUsers() {
        return userRepository.findAll()
                .map(userMapper::toResponse).collectList().map(users -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(users);
                    return apiGetResponse;
                });
    }

    @Override
    public Mono<ApiGetResponse> getUserById(UUID id) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.USER_NOT_FOUND)))
                .map(user -> {
                    UserResponse userResponse = userMapper.toResponse(user);
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(userResponse);
                    return apiGetResponse;
                });
    }

    private Mono<User> performUpdate(User existingUser, UpdateUserRequest request) {
        userMapper.updateEntityFromRequest(request, existingUser);
        existingUser.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(existingUser);
    }

    @Override
    public Mono<ApiResponse> updateStatus(UUID id, Boolean active) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.USER_NOT_FOUND)))
                .flatMap(existingUser -> {
                    existingUser.setActive(active);
                    existingUser.setUpdatedAt(LocalDateTime.now());
                    return userRepository.save(existingUser);
                }).thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiResponse> deleteUser(UUID id) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.USER_NOT_FOUND)))
                .flatMap(userRepository::delete).thenReturn(new ApiResponse());
    }
}
