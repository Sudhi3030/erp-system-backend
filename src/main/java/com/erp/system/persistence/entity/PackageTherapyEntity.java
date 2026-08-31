package com.erp.system.persistence.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@Table("package_therapy")
public class PackageTherapyEntity extends BasicEntity {

    @Id
    private UUID uuid;

    private UUID packageId;

    private UUID therapyId;

    private Integer quantity;
}
