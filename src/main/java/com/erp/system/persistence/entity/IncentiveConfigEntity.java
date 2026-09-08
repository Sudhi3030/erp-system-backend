package com.erp.system.persistence.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@Table("incentive_config")
public class IncentiveConfigEntity extends BasicEntity {

    @Id
    private UUID uuid;

    private UUID doctorId;

    private BigDecimal targetAmount;

    private BigDecimal incentivePercentage;

    private LocalDate effectiveDate;
}
