package com.erp.system.payload.request;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateDailyReportStatusRequest {

    private LocalDate reportDate;
    private String status; // 'Pending Review', 'Reviewed'
    private UUID reviewedBy;

    private UUID userId;
}
