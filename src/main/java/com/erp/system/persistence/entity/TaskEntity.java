package com.erp.system.persistence.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@Table("tasks")
public class TaskEntity extends BasicEntity {

    @Id
    private UUID uuid;

    private String taskDescription;

    private String priority;

    private String status;

    private LocalDate taskDate;

    private UUID userId;

    private Boolean active;
}
