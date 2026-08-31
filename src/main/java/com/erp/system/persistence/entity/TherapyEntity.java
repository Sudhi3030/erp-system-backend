package com.erp.system.persistence.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@Table("therapy")
public class TherapyEntity extends BasicEntity {

    @Id
    private UUID uuid;

    private String name;

    private Integer duration;

    private BigDecimal price;

    private Boolean active;
}
