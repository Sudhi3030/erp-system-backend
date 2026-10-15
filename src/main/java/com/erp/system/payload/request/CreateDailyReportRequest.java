package com.erp.system.payload.request;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateDailyReportRequest {

    private LocalDate reportDate;
    private UUID doctorId;
    private Integer doctorsSubmitted;
    private Integer totalPatients;
    private Integer totalConsultations;
    private Integer totalTherapies;
    private Integer totalFollowUps;
    private Integer totalSocial;
    private BigDecimal totalBoxCash;
    private String summary;

    private UUID userId;
}
