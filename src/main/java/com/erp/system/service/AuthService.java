package com.erp.system.service;

import com.erp.system.payload.request.ForgotPasswordRequest;
import com.erp.system.payload.request.LoginRequest;
import com.erp.system.payload.request.ResetPasswordRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.LoginResponse;
import com.erp.system.payload.response.UserResponse;
import reactor.core.publisher.Mono;

public interface AuthService {

    Mono<ApiGetResponse> login(LoginRequest request);

    Mono<ApiResponse> forgotPassword(ForgotPasswordRequest request);

    Mono<ApiResponse> resetPassword(ResetPasswordRequest request);

    Mono<ApiGetResponse> getMe(String email);
}
