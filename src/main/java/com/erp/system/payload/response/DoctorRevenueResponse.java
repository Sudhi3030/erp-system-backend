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
    private BigDecimal revenue;
    private String attributionNote;

    public BigDecimal getRevenue() {
        return revenue != null ? revenue : (totalRevenue != null ? totalRevenue : BigDecimal.ZERO);
    }

    public String getAttributionNote() {
        return attributionNote != null ? attributionNote : "TBD: Revenue currently attributed entirely to the assigning doctor of the invoice.";
    }
}
