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
@Builder
@ToString(callSuper = true)
@Table("patient_medicine_issue")
public class PatientMedicineIssueEntity extends BasicEntity {

    @Id
    private UUID uuid;

    private String issueNumber;

    private UUID patientId;

    private UUID consultationId;

    private UUID invoiceId;

    private LocalDate issueDate;

    private BigDecimal totalAmount;

    private BigDecimal totalCogs;

    private String status;

    private String notes;
}

