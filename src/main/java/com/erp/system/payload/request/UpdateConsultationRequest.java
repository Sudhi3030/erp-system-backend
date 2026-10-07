package com.erp.system.payload.request;

import com.erp.system.constants.MessageKeyConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class UpdateConsultationRequest {

    @NotNull(message = MessageKeyConstants.UUID_IS_REQUIRED)
    private UUID uuid;

    @NotNull(message = MessageKeyConstants.PATIENT_IS_REQUIRED)
    private UUID patientId;

    private UUID doctorId;

    @NotBlank(message = MessageKeyConstants.CHIEF_COMPLAINT_IS_REQUIRED)
    private String chiefComplaint;

    private String hpi;

    @NotBlank(message = MessageKeyConstants.OBSERVATIONS_IS_REQUIRED)
    private String observations;

    @NotBlank(message = MessageKeyConstants.DIAGNOSIS_IS_REQUIRED)
    private String diagnosis;

    @NotBlank(message = MessageKeyConstants.TREATMENT_PLAN_IS_REQUIRED)
    private String treatmentPlan;

    private Boolean followUpNeeded;

    private LocalDate followUpDate;

    private String followUpType;

    private String priority;

    private String followUpNotes;

    private String status;

    private Boolean active;

    private UUID userId;
}
