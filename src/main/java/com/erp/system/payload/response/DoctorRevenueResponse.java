package com.erp.system.payload.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class DoctorRevenueResponse {

    private UUID doctorId;
    private String doctorName;
    private String period; // "today", "this_week", "this_month", "this_year", "all"
    private Long completedAppointments;
    private BigDecimal totalRevenue;
}
