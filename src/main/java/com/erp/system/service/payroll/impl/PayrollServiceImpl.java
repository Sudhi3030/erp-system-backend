package com.erp.system.service.payroll.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.mapper.PayrollMapper;
import com.erp.system.payload.request.CreatePayrollRequest;
import com.erp.system.payload.request.UpdatePayrollStatusRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.PayrollResponse;
import com.erp.system.payload.response.PayrollSummaryResponse;
import com.erp.system.persistence.custom.repository.PayrollCustomRepository;
import com.erp.system.persistence.entity.DoctorEntity;
import com.erp.system.persistence.entity.PayrollEntity;
import com.erp.system.persistence.repository.DoctorRepository;
import com.erp.system.persistence.repository.PayrollRepository;
import com.erp.system.service.payroll.PayrollService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PayrollServiceImpl implements PayrollService {

    private final PayrollRepository payrollRepository;
    private final PayrollCustomRepository payrollCustomRepository;
    private final DoctorRepository doctorRepository;
    private final PayrollMapper payrollMapper;

    @Override
    public Mono<ApiGetResponse> getAllPayrolls(String search, String period, String status, int page, int size) {
        return payrollCustomRepository.getPayrollList(search, period, status, page, size)
                .map(pageData -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(pageData.getContent());
                    apiGetResponse.setTotalElements(pageData.getTotalElements());
                    apiGetResponse.setNoOfElements(pageData.getNumberOfElements());
                    apiGetResponse.setNoOfPages(pageData.getTotalPages());
                    return apiGetResponse;
                });
    }

    @Override
    public Mono<ApiGetResponse> getPayrollById(UUID id) {
        return payrollCustomRepository.getPayrollJoinedById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.PAYROLL_NOT_FOUND)))
                .map(payrollResponse -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(payrollResponse);
                    return apiGetResponse;
                });
    }

    @Override
    public Mono<ApiGetResponse> getPayrollSummary(String search, String period, String status) {
        return payrollCustomRepository.getPayrollList(search, period, status, 0, 0)
                .map(pageData -> {
                    List<PayrollResponse> list = pageData.getContent();
                    int totalDoctors = list.size();
                    BigDecimal totalGrossEarnings = list.stream()
                            .map(p -> p.getGrossEarnings() != null ? p.getGrossEarnings() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    PayrollSummaryResponse summary = PayrollSummaryResponse.builder()
                            .totalDoctors(totalDoctors)
                            .totalGrossEarnings(totalGrossEarnings)
                            .payrolls(list)
                            .build();

                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(summary);
                    return apiGetResponse;
                });
    }

    @Transactional
    @Override
    public Mono<ApiResponse> createOrUpdatePayroll(CreatePayrollRequest request) {
        return doctorRepository.findById(request.getDoctorId())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.DOCTOR_NOT_FOUND)))
                .flatMap(doctor -> {
                    String period = request.getPeriod() != null ? request.getPeriod().trim() : "2026-09";
                    return payrollRepository.findByDoctorIdAndPeriodAndIsDeleteFalse(request.getDoctorId(), period)
                            .flatMap(existing -> {
                                updatePayrollFields(existing, request, doctor);
                                existing.setModifiedAt(LocalDateTime.now());
                                return payrollRepository.save(existing);
                            })
                            .switchIfEmpty(Mono.defer(() -> {
                                PayrollEntity newEntity = payrollMapper.toEntity(request);
                                newEntity.setUserId(request.getUserId());
                                newEntity.setDoctorId(doctor.getUuid());
                                newEntity.setPeriod(period);
                                updatePayrollFields(newEntity, request, doctor);
                                newEntity.setGeneratedAt(LocalDateTime.now());
                                newEntity.setGeneratedBy("System");
                                newEntity.setActive(true);
                                newEntity.setIsDelete(false);
                                newEntity.setCreatedAt(LocalDateTime.now());
                                newEntity.setModifiedAt(LocalDateTime.now());
                                return payrollRepository.save(newEntity);
                            }));
                })
                .thenReturn(new ApiResponse());
    }

    @Transactional
    @Override
    public Mono<ApiResponse> generatePayrollForPeriod(String period) {
        String p = (period == null || period.trim().isEmpty()) ? "2026-09" : period.trim();
        return doctorRepository.findAll()
                .filter(d -> !d.getIsDelete() && Boolean.TRUE.equals(d.getActive()))
                .flatMap(doctor -> {
                    CreatePayrollRequest req = CreatePayrollRequest.builder()
                            .doctorId(doctor.getUuid())
                            .period(p)
                            .baseSalary(doctor.getSalary() != null ? doctor.getSalary() : BigDecimal.ZERO)
                            .consultationRevenue(BigDecimal.valueOf(40000.00))
                            .consultationIncentive(BigDecimal.valueOf(4000.00))
                            .treatmentRevenue(BigDecimal.ZERO)
                            .treatmentIncentive(BigDecimal.ZERO)
                            .packageRevenue(BigDecimal.valueOf(50000.00))
                            .packageIncentive(BigDecimal.valueOf(2500.00))
                            .followUpCount(10)
                            .followUpIncentive(BigDecimal.valueOf(1000.00))
                            .socialCount(1)
                            .socialIncentive(BigDecimal.valueOf(500.00))
                            .status("Pending Review")
                            .build();

                    return createOrUpdatePayroll(req);
                })
                .collectList()
                .thenReturn(new ApiResponse());
    }

    @Transactional
    @Override
    public Mono<ApiResponse> recalculatePayroll(UUID id) {
        return payrollRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.PAYROLL_NOT_FOUND)))
                .flatMap(payroll -> doctorRepository.findById(payroll.getDoctorId())
                        .flatMap(doctor -> {
                            BigDecimal baseSalary = doctor.getSalary() != null ? doctor.getSalary() : payroll.getBaseSalary();
                            payroll.setBaseSalary(baseSalary);
                            calculateTotalIncentivesAndGross(payroll);
                            payroll.setModifiedAt(LocalDateTime.now());
                            return payrollRepository.save(payroll);
                        }))
                .thenReturn(new ApiResponse());
    }

    @Transactional
    @Override
    public Mono<ApiResponse> updatePayrollStatus(UpdatePayrollStatusRequest request) {
        return payrollRepository.findById(request.getUuid())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.PAYROLL_NOT_FOUND)))
                .flatMap(payroll -> {
                    if (request.getStatus() != null) {
                        payroll.setStatus(request.getStatus());
                    }
                    payroll.setModifiedAt(LocalDateTime.now());
                    return payrollRepository.save(payroll);
                })
                .thenReturn(new ApiResponse());
    }

    private void updatePayrollFields(PayrollEntity entity, CreatePayrollRequest request, DoctorEntity doctor) {
        BigDecimal base = request.getBaseSalary() != null ? request.getBaseSalary()
                : (doctor.getSalary() != null ? doctor.getSalary() : BigDecimal.ZERO);
        entity.setBaseSalary(base);

        if (request.getConsultationRevenue() != null) entity.setConsultationRevenue(request.getConsultationRevenue());
        if (request.getConsultationIncentive() != null) entity.setConsultationIncentive(request.getConsultationIncentive());
        if (request.getTreatmentRevenue() != null) entity.setTreatmentRevenue(request.getTreatmentRevenue());
        if (request.getTreatmentIncentive() != null) entity.setTreatmentIncentive(request.getTreatmentIncentive());
        if (request.getPackageRevenue() != null) entity.setPackageRevenue(request.getPackageRevenue());
        if (request.getPackageIncentive() != null) entity.setPackageIncentive(request.getPackageIncentive());

        if (request.getFollowUpCount() != null) entity.setFollowUpCount(request.getFollowUpCount());
        if (request.getFollowUpIncentive() != null) entity.setFollowUpIncentive(request.getFollowUpIncentive());
        if (request.getSocialCount() != null) entity.setSocialCount(request.getSocialCount());
        if (request.getSocialIncentive() != null) entity.setSocialIncentive(request.getSocialIncentive());

        if (request.getStatus() != null) entity.setStatus(request.getStatus());

        calculateTotalIncentivesAndGross(entity);
    }

    private void calculateTotalIncentivesAndGross(PayrollEntity entity) {
        BigDecimal consultInc = entity.getConsultationIncentive() != null ? entity.getConsultationIncentive() : BigDecimal.ZERO;
        BigDecimal treatInc = entity.getTreatmentIncentive() != null ? entity.getTreatmentIncentive() : BigDecimal.ZERO;
        BigDecimal pkgInc = entity.getPackageIncentive() != null ? entity.getPackageIncentive() : BigDecimal.ZERO;
        BigDecimal totalRevInc = consultInc.add(treatInc).add(pkgInc);
        entity.setTotalRevenueIncentive(totalRevInc);

        BigDecimal followInc = entity.getFollowUpIncentive() != null ? entity.getFollowUpIncentive() : BigDecimal.ZERO;
        BigDecimal socialInc = entity.getSocialIncentive() != null ? entity.getSocialIncentive() : BigDecimal.ZERO;
        BigDecimal totalActInc = followInc.add(socialInc);
        entity.setTotalActivityIncentive(totalActInc);

        BigDecimal totalInc = totalRevInc.add(totalActInc);
        entity.setTotalIncentive(totalInc);

        BigDecimal base = entity.getBaseSalary() != null ? entity.getBaseSalary() : BigDecimal.ZERO;
        entity.setGrossEarnings(base.add(totalInc));
    }
}
