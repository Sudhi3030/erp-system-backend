package com.erp.system.service.impl;

import com.erp.system.payload.request.CreateTaskRequest;
import com.erp.system.payload.request.UpdateTaskRequest;
import com.erp.system.payload.response.TaskResponse;
import com.erp.system.persistence.entity.TaskEntity;
import com.erp.system.persistence.repository.TaskRepository;
import com.erp.system.service.task.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;

@SpringBootTest
class TaskServiceImplTest {

    @Autowired
    private TaskService taskService;

    @MockBean
    private TaskRepository taskRepository;

    @MockBean
    private com.erp.system.persistence.custom.repository.TaskCustomRepository taskCustomRepository;

    private TaskEntity taskEntity;
    private UUID taskId;
    private UUID userId;

    @BeforeEach
    void setUp() {
        taskId = UUID.randomUUID();
        userId = UUID.randomUUID();

        taskEntity = new TaskEntity();
        taskEntity.setUuid(taskId);
        taskEntity.setTaskDescription("Review patient charts");
        taskEntity.setPriority("Medium");
        taskEntity.setStatus("Pending");
        taskEntity.setTaskDate(LocalDate.now());
        taskEntity.setUserId(userId);
        taskEntity.setActive(true);
        taskEntity.setIsDelete(false);
    }

    @Test
    void testGetAllTasks() {
        TaskResponse taskResponse = TaskResponse.builder()
                .uuid(taskId)
                .taskDescription("Review patient charts")
                .priority("Medium")
                .status("Pending")
                .taskDate(LocalDate.now())
                .userId(userId)
                .active(true)
                .build();

        org.springframework.data.domain.Page<TaskResponse> pageData = new org.springframework.data.domain.PageImpl<>(
                List.of(taskResponse),
                org.springframework.data.domain.PageRequest.of(0, 10),
                1L
        );

        Mockito.when(taskCustomRepository.getTaskList(any(UUID.class), anyString(), anyInt(), anyInt()))
                .thenReturn(Mono.just(pageData));

        StepVerifier.create(taskService.getAllTasks(userId, "Review", 0, 10))
                .assertNext(response -> {
                    assertNotNull(response);
                    List<TaskResponse> list = (List<TaskResponse>) response.getResult();
                    assertEquals(1, list.size());
                    assertEquals("Review patient charts", list.get(0).getTaskDescription());
                })
                .verifyComplete();
    }

    @Test
    void testGetTaskById_Success() {
        Mockito.when(taskRepository.findById(taskId))
                .thenReturn(Mono.just(taskEntity));

        StepVerifier.create(taskService.getTaskById(taskId))
                .assertNext(response -> {
                    assertNotNull(response);
                    TaskResponse resp = (TaskResponse) response.getResult();
                    assertEquals("Review patient charts", resp.getTaskDescription());
                })
                .verifyComplete();
    }

    @Test
    void testCreateTask_Success() {
        Mockito.when(taskRepository.save(any(TaskEntity.class)))
                .thenReturn(Mono.just(taskEntity));

        CreateTaskRequest request = CreateTaskRequest.builder()
                .taskDescription("Review patient charts")
                .priority("Medium")
                .status("Pending")
                .taskDate(LocalDate.now())
                .userId(userId)
                .build();

        StepVerifier.create(taskService.createTask(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testUpdateTask_Success() {
        Mockito.when(taskRepository.findById(taskId))
                .thenReturn(Mono.just(taskEntity));

        Mockito.when(taskRepository.save(any(TaskEntity.class)))
                .thenReturn(Mono.just(taskEntity));

        UpdateTaskRequest request = UpdateTaskRequest.builder()
                .uuid(taskId)
                .taskDescription("Review patient charts (Updated)")
                .priority("High")
                .status("In Progress")
                .taskDate(LocalDate.now())
                .userId(userId)
                .active(true)
                .build();

        StepVerifier.create(taskService.updateTask(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testUpdateTaskStatus_Success() {
        Mockito.when(taskRepository.findById(taskId))
                .thenReturn(Mono.just(taskEntity));

        Mockito.when(taskRepository.save(any(TaskEntity.class)))
                .thenReturn(Mono.just(taskEntity));

        StepVerifier.create(taskService.updateTaskStatus(taskId, "Completed"))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testDeleteTask_Success() {
        Mockito.when(taskRepository.findById(taskId))
                .thenReturn(Mono.just(taskEntity));

        Mockito.when(taskRepository.save(any(TaskEntity.class)))
                .thenReturn(Mono.just(taskEntity));

        StepVerifier.create(taskService.deleteTask(taskId))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }
}
