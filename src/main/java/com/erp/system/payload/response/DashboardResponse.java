package com.erp.system.payload.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class DashboardResponse {
    private long totalPatients;
    private long newPatients;
    private long totalDoctors;
    private double totalRevenue;
    private double pendingPayments;
    private long newLeadsCount;
    private long pendingSocial;
    private long pendingFollowUps;
    private List<RevenueTrend> revenueTrend;
    private List<LeadSource> leadSources;
    private List<TopDoctor> topDoctors;
    private long todaysConsultations;
    private long todaysTherapies;
    private long pendingDailyReports;

    @Data
    @Builder
    public static class RevenueTrend {
        private String month;
        private double revenue;
    }

    @Data
    @Builder
    public static class LeadSource {
        private String name;
        private long value;
    }

    @Data
    @Builder
    public static class TopDoctor {
        private String name;
        private long consultationCount;
        private long patients;
    }
}