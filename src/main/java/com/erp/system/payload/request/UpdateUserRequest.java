package com.erp.system.payload.request;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.payload.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class UpdateUserRequest {

    @NotNull(message = MessageKeyConstants.UUID_IS_REQUIRED)
    private UUID uuid;

    @NotBlank(message = MessageKeyConstants.NAME_IS_REQUIRED)
    private String name;

    @NotBlank(message = MessageKeyConstants.EMAIL_IS_REQUIRED)
    @Email(message = MessageKeyConstants.EMAIL_MUST_BE_VALID)
    private String email;

    private String phone;

    private UUID roleId;

    private String roleName;

    private Role role;

    private String photo;

    private UUID userId;

    private String address;

    private String speciality;

    private String about;
}
