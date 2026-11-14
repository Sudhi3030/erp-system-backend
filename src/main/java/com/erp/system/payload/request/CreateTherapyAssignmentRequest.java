package com.erp.system.payload.request;

import com.erp.system.constants.MessageKeyConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class CreateTherapyAssignmentRequest {

    @NotNull(message = MessageKeyConstants.PATIENT_IS_REQUIRED)
    private UUID patientId;

    @NotBlank(message = MessageKeyConstants.ASSIGNMENT_TYPE_IS_REQUIRED)
    private String assignmentType; // 'Standalone' or 'Package'

    private UUID therapyId;

    private List<UUID> therapyIds;

    private List<TherapyAssignmentItemRequest> items;

    private List<TherapyAssignmentMedicineRequest> medicines;

    private List<TherapyAssignmentMedicineRequest> medicineItems;

    private UUID medicineId;

    private List<UUID> medicineIds;

    private Integer medicineQuantity;

    private BigDecimal medicinePrice;

    private BigDecimal medicineFees;

    private UUID packageId;

    private BigDecimal doctorFees;

    private LocalDate assignedDate;

    private java.time.LocalTime assignedTime;

    private UUID userId;
}
