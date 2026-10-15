package com.erp.system.persistence.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@Table("doctor")
public class DoctorEntity extends BasicEntity {

    @Id
    private UUID uuid;

    private UUID userId;

    private String name;

    private String email;

    private String phone;

    private String photo;

    private String speciality;

    private String degree;

    private String experience;

    private BigDecimal fees;

    private BigDecimal salary;

    private String address1;

    private String address2;

    private String about;

    private Boolean available;
}
