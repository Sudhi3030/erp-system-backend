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
@Table("therapy_assignment")
public class TherapyAssignmentEntity extends BasicEntity {

    @Id
    private UUID uuid;

    private UUID patientId;

    private String assignmentType; // 'Standalone' or 'Package'

    private UUID therapyId;

    private UUID packageId;

    private UUID medicineId;

    private Integer medicineQuantity;

    private BigDecimal medicinePrice;

    private BigDecimal doctorFees;

    private LocalDate assignedDate;
    private java.time.LocalTime assignedTime;

    private String status;

    private Boolean active;
}
