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
@Table("permissions")
public class PermissionsEntity  extends BasicEntity{

    @Id
    private UUID uuid;
    private String permissionName;
    private UUID screenId;
    private String description;
    private UUID roleId;

}
