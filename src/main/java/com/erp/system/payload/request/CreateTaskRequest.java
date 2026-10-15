package com.erp.system.payload.request;

import com.erp.system.constants.MessageKeyConstants;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class CreateTaskRequest {

    @NotBlank(message = MessageKeyConstants.TASK_DESCRIPTION_IS_REQUIRED)
    private String taskDescription;

    private String priority;

    private String status;

    private LocalDate taskDate;

    private UUID userId;
}
