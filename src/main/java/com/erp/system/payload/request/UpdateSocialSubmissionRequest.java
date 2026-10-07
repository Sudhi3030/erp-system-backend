package com.erp.system.payload.request;

import com.erp.system.constants.MessageKeyConstants;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class UpdateSocialSubmissionRequest {

    @NotNull(message = MessageKeyConstants.UUID_IS_REQUIRED)
    private UUID uuid;

    private String contentType;

    private String title;

    private String description;

    private String contentCaption;

    private String urlLink;

    private String linkDescription;

    private Boolean active;

    private UUID userId;
}
