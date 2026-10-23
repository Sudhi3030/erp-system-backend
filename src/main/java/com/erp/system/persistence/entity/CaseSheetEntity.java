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
@Table("case_sheet")
public class CaseSheetEntity extends BasicEntity {

    @Id
    private UUID uuid;

    private UUID patientId;

    private LocalDate visitDate;

    private String presentComplaints;

    private BigDecimal height;

    private BigDecimal weight;

    private String bloodPressure;

    private Integer heartRate;

    private Integer respiratoryRate;

    private BigDecimal temperature;

    private String obgHistory;

    private String appetite;

    private String sleep;

    private String bowel;

    private String micturition;

    private String thirst;

    private String addiction;

    private String gpe;

    private String systemicExamination;

    private String generalDiagnosis;

    // Pulse Diagnosis
    private String pulseLu;
    private String pulseLi;
    private String pulseSt;
    private String pulseSp;
    private String pulseTw;
    private String pulsePc;
    private String pulseHt;
    private String pulseSi;
    private String pulseLiv;
    private String pulseGb;
    private String pulseUb;
    private String pulseKid;

    private String finalDiagnosis;

    private String doctorSignature;
}
