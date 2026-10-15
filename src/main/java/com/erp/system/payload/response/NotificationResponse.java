package com.erp.system.payload.response;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class NotificationResponse {

    private UUID uuid;
    private UUID userId;
    private String title;
    private String message;
    private String type;
    private UUID referenceId;
    private LocalDate dueDate;
    private Boolean isRead;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
}
