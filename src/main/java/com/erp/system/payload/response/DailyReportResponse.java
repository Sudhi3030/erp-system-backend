package com.erp.system.payload.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class DailyReportResponse {

    private UUID uuid;
    private LocalDate reportDate;
    private UUID doctorId;
    private String doctorName;
    private Integer doctorsSubmitted;
    private Integer totalPatients;
    private Integer totalConsultations;
    private Integer totalTherapies;
    private Integer totalFollowUps;
    private Integer totalSocial;
    private BigDecimal totalBoxCash;
    private String status;
    private String summary;
    private UUID reviewedBy;
    private LocalDateTime reviewedAt;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
}
