package com.erp.system.payload.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class RoleRequest {

    private UUID uuid;

    @NotBlank(message = "Role name is required")
    private String roleName;

    private String description;

    private List<UUID> permissionIds;
}
