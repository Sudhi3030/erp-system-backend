package com.erp.system.payload.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class PatientMedicineSummaryResponse {

    private UUID patientId;
    private String patientName;
    private String idNumber;
    private String phoneNumber;
    private Long totalIssuesCount;
    private BigDecimal totalBilledAmount;
    private BigDecimal totalPaidAmount;
    private BigDecimal totalOutstandingAmount;
    private LocalDate lastIssueDate;
}

