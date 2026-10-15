package com.erp.system.payload.request;

import jakarta.validation.constraints.NotBlank;
import java.util.UUID;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class UpdateFollowUpStatusRequest {

    @NotBlank(message = "Status is required")
    private String status;

    private UUID userId;
}
