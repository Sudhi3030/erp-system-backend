package com.erp.system.payload.request;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.payload.enums.AppointmentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class UpdateAppointmentRequest {

    @NotNull(message = MessageKeyConstants.UUID_IS_REQUIRED)
    private UUID uuid;

    @NotNull(message = MessageKeyConstants.PATIENT_IS_REQUIRED)
    private UUID patientId;

    @NotNull(message = MessageKeyConstants.DOCTOR_IS_REQUIRED)
    private UUID doctorId;

    @NotNull(message = MessageKeyConstants.DATE_IS_REQUIRED)
    private LocalDate appointmentDate;

    @NotNull(message = MessageKeyConstants.TIME_IS_REQUIRED)
    private LocalTime appointmentTime;

    @NotNull(message = "Status is required")
    private AppointmentStatus status;

    private UUID userId;
}
