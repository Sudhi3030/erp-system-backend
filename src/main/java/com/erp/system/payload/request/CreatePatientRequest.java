package com.erp.system.payload.request;

import com.erp.system.constants.MessageKeyConstants;
import jakarta.validation.constraints.Email;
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
public class CreatePatientRequest {

    private String patientId;

    @NotBlank(message = MessageKeyConstants.NAME_IS_REQUIRED)
    private String name;

    @Email(message = MessageKeyConstants.EMAIL_MUST_BE_VALID)
    private String email;

    @NotBlank(message = MessageKeyConstants.PHONE_IS_REQUIRED)
    private String phoneNumber;

    private LocalDate dateOfBirth;

    private Integer age;

    private String gender;

    private String occupation;

    private String address;

    private String leadSource;

    @NotNull(message = MessageKeyConstants.DOCTOR_IS_REQUIRED)
    private UUID assignedDoctor;

    private String reasons;

    private Integer numberOfSessions;

    private Integer followUpInterval;

    private UUID userId;
}
