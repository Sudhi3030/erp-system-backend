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
public class TherapySessionResponse {

    private UUID uuid;
    private UUID patientId;
    private String patientName;
    private UUID therapyAssignmentId;
    private UUID therapyId;
    private String therapyName;
    private Integer sessionNumber;
    private LocalDate sessionDate;
    private java.time.LocalTime sessionTime;
    private UUID userId;
    private String status;
    private String remarks;
    private LocalDateTime createdAt;
}
