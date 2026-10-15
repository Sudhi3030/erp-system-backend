package com.erp.system.payload.request;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class UpdateUserStatusRequest {

    @NotNull(message = "Active status is required")
    private Boolean active;

    private UUID userId;
}
