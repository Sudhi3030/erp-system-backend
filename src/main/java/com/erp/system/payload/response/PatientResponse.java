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
public class PatientResponse {

    private UUID uuid;

    private String patientId;

    private String idNumber;

    private LocalDate registrationDate;

    private String name;

    private String email;

    private String phoneNumber;

    private LocalDate dateOfBirth;

    private Integer age;

    private String gender;

    private String occupation;

    private String address;

    private String leadSource;

    private UUID assignedDoctor;

    private String doctorName;

    private String assignedDoctorName;

    private Boolean active;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;

    private String reasons;

    private Integer numberOfSessions;

    private Integer followUpInterval;
}
