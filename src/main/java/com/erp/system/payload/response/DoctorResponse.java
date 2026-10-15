package com.erp.system.payload.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class DoctorResponse {

    private UUID uuid;

    private UUID userId;

    private String name;

    private String email;

    private String phone;

    private String speciality;

    private String degree;

    private String experience;

    private BigDecimal fees;

    private BigDecimal salary;

    private String address1;

    private String address2;

    private String about;

    private Boolean available;

    private String photo;

    private Boolean active;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;
}
