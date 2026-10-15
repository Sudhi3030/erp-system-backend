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
@Table("consultation")
public class ConsultationEntity extends BasicEntity {

    @Id
    private UUID uuid;

    private UUID patientId;

    private UUID doctorId;

    private String chiefComplaint;

    private String hpi;

    private String observations;

    private String diagnosis;

    private String treatmentPlan;

    private Boolean followUpNeeded;

    private LocalDate followUpDate;

    private String followUpType;

    private String priority;

    private String followUpNotes;

    private String status;

    private Boolean active;
}
