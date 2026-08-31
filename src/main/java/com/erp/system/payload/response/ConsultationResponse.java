package com.erp.system.payload.response;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class ConsultationResponse {

    private UUID uuid;
    private UUID patientId;
    private String patientName;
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
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
}
