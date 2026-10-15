package com.erp.system.persistence.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@Table("daily_report")
public class DailyReportEntity extends BasicEntity {

    @Id
    private UUID uuid;

    private LocalDate reportDate;

    private UUID doctorId;

    private Integer doctorsSubmitted;

    private Integer totalPatients;

    private Integer totalConsultations;

    private Integer totalTherapies;

    private Integer totalFollowUps;

    private Integer totalSocial;

    private BigDecimal totalBoxCash;

    private String status; // 'Pending Review', 'Reviewed'

    private String summary;

    private UUID reviewedBy;

    private LocalDateTime reviewedAt;

    private Boolean active;
}
