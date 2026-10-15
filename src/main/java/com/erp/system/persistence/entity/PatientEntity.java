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
@Table("patient")
public class PatientEntity extends BasicEntity {

    @Id
    private UUID uuid;

    private String idNumber;

    private LocalDate registrationDate;

    private String name;

    private String email;

    private String phoneNumber;

    private LocalDate dateOfBirth;

    @org.springframework.data.annotation.Transient
    private Integer age;

    private String gender;

    private String occupation;

    private String address;

    private String leadSource;

    private UUID assignedDoctor;

    private String reasons;

    private Integer numberOfSessions;

    private Integer followUpInterval;
}
