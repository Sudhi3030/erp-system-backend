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
public class FollowUpResponse {

    private UUID uuid;
    private LocalDate dueDate;
    private UUID patientId;
    private String patientName;
    private UUID doctorId;
    private String doctorName;
    private String type;
    private String priority;
    private String status;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;

    public String getNotes() {
        return description;
    }
}
