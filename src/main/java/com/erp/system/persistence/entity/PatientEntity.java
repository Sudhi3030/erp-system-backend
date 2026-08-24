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
@Builder
@ToString(callSuper = true)
@Table("patient")
public class PatientEntity extends BasicEntity {

    @Id
    private UUID uuid;

    private String idNumber;

    private LocalDate registrationDate;

    private String name;

    private String phoneNumber;

    private Integer age;

    private String gender;

    private String occupation;

    private String address;
}
