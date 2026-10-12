package com.erp.system.service.task.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.mapper.TaskMapper;
import com.erp.system.payload.request.CreateTaskRequest;
import com.erp.system.payload.request.UpdateTaskRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.persistence.custom.repository.TaskCustomRepository;
import com.erp.system.persistence.entity.TaskEntity;
import com.erp.system.persistence.repository.TaskRepository;
import com.erp.system.service.task.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final TaskCustomRepository taskCustomRepository;
    private final TaskMapper taskMapper;

    @Override
    public Mono<ApiGetResponse> getAllTasks(UUID userId, String search, int page, int size) {
        return taskCustomRepository.getTaskList(userId, search, page, size)
                .map(pageData -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(pageData.getContent());
                    apiGetResponse.setTotalElements(pageData.getTotalElements());
                    apiGetResponse.setNoOfElements(pageData.getNumberOfElements());
                    apiGetResponse.setNoOfPages(pageData.getTotalPages());
                    return apiGetResponse;
                });
    }

    @Override
    public Mono<ApiGetResponse> getTaskById(UUID id) {
        return taskRepository.findById(id)
                .filter(t -> !t.getIsDelete())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.TASK_NOT_FOUND)))
                .map(taskMapper::toResponse)
                .map(response -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(response);
                    return apiGetResponse;
                });
    }

    @Transactional
    @Override
    public Mono<ApiResponse> createTask(CreateTaskRequest request) {
        TaskEntity task = taskMapper.toEntity(request);
        task.setUserId(request.getUserId());
        if (task.getPriority() == null || task.getPriority().trim().isEmpty()) {
            task.setPriority("Medium");
        }
        if (task.getStatus() == null || task.getStatus().trim().isEmpty()) {
            task.setStatus("Pending");
        }
        if (task.getTaskDate() == null) {
            task.setTaskDate(LocalDate.now());
        }
        task.setActive(true);
        task.setIsDelete(false);
        task.setCreatedAt(LocalDateTime.now());
        task.setModifiedAt(LocalDateTime.now());

        return taskRepository.save(task)
                .thenReturn(new ApiResponse());
    }

    @Transactional
    @Override
    public Mono<ApiResponse> updateTask(UpdateTaskRequest request) {
        return taskRepository.findById(request.getUuid())
                .filter(t -> !t.getIsDelete())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.TASK_NOT_FOUND)))
                .flatMap(existingTask -> {
                    taskMapper.updateEntityFromRequest(request, existingTask);
                    existingTask.setUserId(request.getUserId());
                    existingTask.setModifiedAt(LocalDateTime.now());
                    return taskRepository.save(existingTask);
                })
                .thenReturn(new ApiResponse());
    }

    @Transactional
    @Override
    public Mono<ApiResponse> updateTaskStatus(UUID id, String status) {
        return taskRepository.findById(id)
                .filter(t -> !t.getIsDelete())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.TASK_NOT_FOUND)))
                .flatMap(existingTask -> {
                    existingTask.setStatus(status);
                    existingTask.setModifiedAt(LocalDateTime.now());
                    return taskRepository.save(existingTask);
                })
                .thenReturn(new ApiResponse());
    }

    @Transactional
    @Override
    public Mono<ApiResponse> deleteTask(UUID id) {
        return taskRepository.findById(id)
                .filter(t -> !t.getIsDelete())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.TASK_NOT_FOUND)))
                .flatMap(existingTask -> {
                    existingTask.setIsDelete(true);
                    existingTask.setActive(false);
                    existingTask.setModifiedAt(LocalDateTime.now());
                    return taskRepository.save(existingTask);
                })
                .thenReturn(new ApiResponse());
    }
}
