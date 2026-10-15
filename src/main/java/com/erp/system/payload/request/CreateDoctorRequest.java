package com.erp.system.payload.request;

import com.erp.system.constants.MessageKeyConstants;
import java.util.UUID;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class CreateDoctorRequest {

    @NotBlank(message = MessageKeyConstants.NAME_IS_REQUIRED)
    private String name;

    @NotBlank(message = MessageKeyConstants.EMAIL_IS_REQUIRED)
    @Email(message = MessageKeyConstants.EMAIL_MUST_BE_VALID)
    private String email;

    private String phone;

    private String speciality;

    @NotBlank(message = MessageKeyConstants.DEGREE_IS_REQUIRED)
    private String degree;

    private String experience;

    @NotNull(message = MessageKeyConstants.FEES_IS_REQUIRED)
    private BigDecimal fees;

    private BigDecimal salary;

    @NotBlank(message = MessageKeyConstants.ADDRESS_IS_REQUIRED)
    private String address1;

    private String address2;

    private String about;

    private String photo;

    private UUID userId;
}
