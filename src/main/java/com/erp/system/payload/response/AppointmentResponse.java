package com.erp.system.payload.response;

import com.erp.system.payload.enums.AppointmentStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class AppointmentResponse {

    private UUID uuid;

    private UUID patientId;

    private String patientName;

    private UUID doctorId;

    private String doctorName;

    private LocalDate appointmentDate;

    private LocalTime appointmentTime;

    private AppointmentStatus status;

    private String cancelReason;

    private String deleteReason;

    private BigDecimal fees;

    private Boolean active;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;
}
