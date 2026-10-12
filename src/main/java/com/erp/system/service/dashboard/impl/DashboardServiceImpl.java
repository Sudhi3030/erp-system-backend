package com.erp.system.service.dashboard.impl;

import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.DashboardResponse;
import com.erp.system.persistence.repository.*;
import com.erp.system.service.dashboard.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final ConsultationRepository consultationRepository;

    @Override
    public Mono<ApiGetResponse> getAdminDashboard() {
        // For now, we will return some aggregated data and mock the complex analytics
        // To fully implement this, we need complex SQL aggregations or criteria builders.
        
        return Mono.zip(
                patientRepository.countByIsDeleteFalse(),
                doctorRepository.countByIsDeleteFalse(),
                consultationRepository.countByIsDeleteFalse()
        ).map(tuple -> {
            long totalPatients = tuple.getT1();
            long totalDoctors = tuple.getT2();
            long totalConsultations = tuple.getT3();

            DashboardResponse response = DashboardResponse.builder()
                    .totalPatients(totalPatients)
                    .newPatients(0) // Requires date filtering
                    .totalDoctors(totalDoctors)
                    .totalRevenue(0.0) // Requires Payment aggregations
                    .pendingPayments(0.0)
                    .newLeadsCount(0)
                    .pendingSocial(0)
                    .pendingFollowUps(0)
                    .todaysConsultations(totalConsultations)
                    .todaysTherapies(0)
                    .pendingDailyReports(0)
                    .revenueTrend(List.of())
                    .leadSources(List.of())
                    .topDoctors(List.of())
                    .build();

            ApiGetResponse apiResponse = new ApiGetResponse();
            apiResponse.setResult(response);
            return apiResponse;
        });
    }
}