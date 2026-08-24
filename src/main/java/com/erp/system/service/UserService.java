package com.erp.system.service;

import com.erp.system.payload.request.CreateUserRequest;
import com.erp.system.payload.request.UpdateUserRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.UserResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface UserService {

    Mono<ApiGetResponse>  getAllUsers();

    Mono<ApiGetResponse> getUserById(UUID id);

    Mono<ApiResponse> createUser(CreateUserRequest request);

    Mono<ApiResponse> updateUser(UpdateUserRequest request);

    Mono<ApiResponse> updateStatus(UUID id, Boolean active);

    Mono<ApiResponse> deleteUser(UUID id);
}
