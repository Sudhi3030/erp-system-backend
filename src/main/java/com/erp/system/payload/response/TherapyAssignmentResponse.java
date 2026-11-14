package com.erp.system.payload.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class TherapyAssignmentResponse {

    private UUID uuid;
    private UUID patientId;
    private String patientName;
    private String assignmentType;
    private UUID therapyId;
    private String therapyName;
    private UUID packageId;
    private String packageName;
    private UUID medicineId;
    private String medicineName;
    private Integer medicineQuantity;
    private BigDecimal medicinePrice;
    private BigDecimal doctorFees;
    private LocalDate assignedDate;
    private java.time.LocalTime assignedTime;
    private UUID userId;
    private String status;
    private Boolean active;
    private LocalDateTime createdAt;
}
