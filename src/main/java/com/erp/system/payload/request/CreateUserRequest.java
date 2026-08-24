package com.erp.system.payload.request;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.persistence.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class CreateUserRequest {

    @NotBlank(message = MessageKeyConstants.NAME_IS_REQUIRED)
    private String name;

    @NotBlank(message = MessageKeyConstants.EMAIL_IS_REQUIRED)
    @Email(message = MessageKeyConstants.EMAIL_MUST_BE_VALID)
    private String email;

    private String phone;

    @NotBlank(message = MessageKeyConstants.PASSWORD_IS_REQUIRED)
    private String password;

    @NotNull(message = MessageKeyConstants.ROLE_IS_REQUIRED)
    private Role role;

    private String photo;
}
