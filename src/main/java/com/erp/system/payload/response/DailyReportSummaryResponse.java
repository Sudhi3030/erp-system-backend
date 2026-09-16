package com.erp.system.payload.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class DailyReportSummaryResponse {

    private LocalDate reportDate;
    private String status; // Overall status for the date
    private Integer totalDoctors;
    private Integer totalPatients;
    private Integer totalConsultations;
    private Integer totalTherapies;
    private BigDecimal totalBoxCash;
    private List<DailyReportResponse> doctorSubmissions;
}
