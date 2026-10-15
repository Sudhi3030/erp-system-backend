package com.erp.system.service.appointment;

import com.erp.system.payload.request.BaseRequest;
import com.erp.system.payload.request.CreateAppointmentRequest;
import com.erp.system.payload.request.UpdateAppointmentRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface AppointmentService {

    Mono<ApiGetResponse> getAllAppointments(BaseRequest baseRequest);

    Mono<ApiGetResponse> getAppointmentById(UUID id);

    Mono<ApiResponse> createAppointment(CreateAppointmentRequest request);

    Mono<ApiResponse> updateAppointment(UpdateAppointmentRequest request);

    Mono<ApiResponse> completeAppointment(UUID id);

    Mono<ApiResponse> cancelAppointment(UUID id, String reason);

    Mono<ApiResponse> deleteAppointment(UUID id, String reason);
}
