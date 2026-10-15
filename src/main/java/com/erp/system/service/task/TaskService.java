package com.erp.system.service.task;

import com.erp.system.payload.request.CreateTaskRequest;
import com.erp.system.payload.request.UpdateTaskRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface TaskService {

    Mono<ApiGetResponse> getAllTasks(UUID userId, String search, int page, int size);

    Mono<ApiGetResponse> getTaskById(UUID id);

    Mono<ApiResponse> createTask(CreateTaskRequest request);

    Mono<ApiResponse> updateTask(UpdateTaskRequest request);

    Mono<ApiResponse> updateTaskStatus(UUID id, String status);

    Mono<ApiResponse> deleteTask(UUID id);
}
