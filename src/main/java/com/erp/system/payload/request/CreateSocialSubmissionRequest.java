package com.erp.system.payload.request;

import com.erp.system.constants.MessageKeyConstants;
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
public class CreateSocialSubmissionRequest {

    @NotNull(message = MessageKeyConstants.DOCTOR_IS_REQUIRED)
    private UUID doctorId;

    @NotBlank(message = MessageKeyConstants.CONTENT_TYPE_IS_REQUIRED)
    private String contentType;

    @NotBlank(message = MessageKeyConstants.TITLE_IS_REQUIRED)
    private String title;

    @NotBlank(message = MessageKeyConstants.DESCRIPTION_IS_REQUIRED)
    private String description;

    @NotBlank(message = MessageKeyConstants.CONTENT_CAPTION_IS_REQUIRED)
    private String contentCaption;

    private String urlLink;

    private String linkDescription;

    private UUID userId;
}
