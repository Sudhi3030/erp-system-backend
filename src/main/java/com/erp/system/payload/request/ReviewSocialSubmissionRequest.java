package com.erp.system.payload.request;

import com.erp.system.constants.MessageKeyConstants;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class ReviewSocialSubmissionRequest {

    @NotBlank(message = MessageKeyConstants.STATUS_IS_REQUIRED)
    private String status; // "Approved" or "Rejected"

    private String rejectionReason;

    private UUID reviewedBy;
}
