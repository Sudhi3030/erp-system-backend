package com.erp.system.payload.response;

import com.erp.system.persistence.entity.PermissionsEntity;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class RoleResponseDto {

    private UUID uuid;
    private String roleName;
    private String description;
    private Boolean active;
    private List<PermissionsEntity> permissions;
}
