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
@Table("notifications")
public class NotificationEntity extends BasicEntity {

    @Id
    private UUID uuid;

    private UUID userId;

    private String title;

    private String message;

    private String type;

    private UUID referenceId;

    private LocalDate dueDate;

    private Boolean isRead;

    private Boolean active;
}
