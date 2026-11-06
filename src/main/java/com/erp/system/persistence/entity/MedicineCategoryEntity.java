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
@Table("medicine_category")
public class MedicineCategoryEntity extends BasicEntity {

    @Id
    private UUID uuid;

    private String name;

    private String description;
}

