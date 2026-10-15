package com.erp.system.payload.request;

import com.erp.system.constants.MessageKeyConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class UpdateTaskRequest {

    @NotNull(message = MessageKeyConstants.UUID_IS_REQUIRED)
    private UUID uuid;

    @NotBlank(message = MessageKeyConstants.TASK_DESCRIPTION_IS_REQUIRED)
    private String taskDescription;

    private String priority;

    private String status;

    private LocalDate taskDate;

    private UUID userId;

    private Boolean active;
}
