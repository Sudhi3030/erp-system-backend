package com.erp.system.payload.request;

import com.erp.system.constants.MessageKeyConstants;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class ResetPasswordRequest {

    @NotBlank(message = "{" + MessageKeyConstants.TOKEN_IS_REQUIRED + "}")
    private String token;

    @NotBlank(message = "{" + MessageKeyConstants.PASSWORD_IS_REQUIRED + "}")
    private String newPassword;
}
