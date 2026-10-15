package com.erp.system.payload.request;

import com.erp.system.constants.MessageKeyConstants;
import java.util.UUID;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class LoginRequest {

    @NotBlank(message = "{" + MessageKeyConstants.EMAIL_IS_REQUIRED + "}")
    @Email(message = "{" + MessageKeyConstants.EMAIL_MUST_BE_VALID + "}")
    private String email;

    @NotBlank(message = "{" + MessageKeyConstants.PASSWORD_IS_REQUIRED + "}")
    private String password;
}
