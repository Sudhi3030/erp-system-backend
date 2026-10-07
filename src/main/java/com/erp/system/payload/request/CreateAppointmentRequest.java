package com.erp.system.payload.request;

import com.erp.system.constants.MessageKeyConstants;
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
public class CreateAppointmentRequest {

    @NotNull(message = MessageKeyConstants.PATIENT_IS_REQUIRED)
    private UUID patientId;

    @NotNull(message = MessageKeyConstants.DOCTOR_IS_REQUIRED)
    private UUID doctorId;

    @NotNull(message = MessageKeyConstants.DATE_IS_REQUIRED)
    private LocalDate appointmentDate;

    @NotNull(message = MessageKeyConstants.TIME_IS_REQUIRED)
    private LocalTime appointmentTime;

    private UUID userId;
}
