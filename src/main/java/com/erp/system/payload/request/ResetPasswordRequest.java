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
public class ResetPasswordRequest {

    @NotBlank(message = "{" + MessageKeyConstants.EMAIL_IS_REQUIRED + "}")
    @Email(message = "{" + MessageKeyConstants.EMAIL_MUST_BE_VALID + "}")
    private String email;

    @NotBlank(message = "{" + MessageKeyConstants.OLD_PASSWORD_IS_REQUIRED + "}")
    private String oldPassword;

    @NotBlank(message = "{" + MessageKeyConstants.NEW_PASSWORD_IS_REQUIRED + "}")
    private String newPassword;

    @NotBlank(message = "{" + MessageKeyConstants.CONFIRM_PASSWORD_IS_REQUIRED + "}")
    private String confirmPassword;
}

