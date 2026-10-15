package com.erp.system.persistence.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(callSuper = true)
@Table("role_permissions_mapping")
public class RolePermissionMappingEntity extends BasicEntity{

    @Id
    private UUID uuid;
    private UUID roleId;
    private UUID permissionId;

}
