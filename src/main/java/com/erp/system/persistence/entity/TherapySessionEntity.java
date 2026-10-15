package com.erp.system.persistence.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@Table("therapy_session")
public class TherapySessionEntity extends BasicEntity {

    @Id
    private UUID uuid;

    private UUID patientId;

    private UUID therapyAssignmentId;

    private UUID therapyId;

    private Integer sessionNumber;

    private LocalDate sessionDate;
    private java.time.LocalTime sessionTime;

    private String status; // 'Pending', 'Completed', 'Cancelled'

    private String remarks;

    private Boolean active;
}
