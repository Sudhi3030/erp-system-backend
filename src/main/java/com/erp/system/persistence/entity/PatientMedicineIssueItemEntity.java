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
@Builder
@ToString(callSuper = true)
@Table("patient_medicine_issue_item")
public class PatientMedicineIssueItemEntity extends BasicEntity {

    @Id
    private UUID uuid;

    private UUID issueId;

    private UUID medicineId;

    private UUID batchId;

    private Integer quantity;

    private BigDecimal unitPrice;

    private BigDecimal costPrice;

    private BigDecimal totalPrice;
}

