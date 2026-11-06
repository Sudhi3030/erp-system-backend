package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.PatientMedicineIssueEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.UUID;

@Repository
public interface PatientMedicineIssueRepository extends R2dbcRepository<PatientMedicineIssueEntity, UUID> {

    Mono<PatientMedicineIssueEntity> findByUuidAndIsDeleteFalse(UUID uuid);

    Flux<PatientMedicineIssueEntity> findByPatientIdAndIsDeleteFalseOrderByIssueDateDesc(UUID patientId);

    Flux<PatientMedicineIssueEntity> findByConsultationIdAndIsDeleteFalse(UUID consultationId);

    @Query("SELECT * FROM patient_medicine_issue " +
           "WHERE (:patientId::uuid IS NULL OR patient_id = :patientId::uuid) " +
           "AND (:startDate::date IS NULL OR issue_date >= :startDate) " +
           "AND (:endDate::date IS NULL OR issue_date <= :endDate) " +
           "AND is_delete = false ORDER BY issue_date DESC, created_at DESC LIMIT :limit OFFSET :offset")
    Flux<PatientMedicineIssueEntity> searchIssues(UUID patientId, LocalDate startDate, LocalDate endDate, int limit, long offset);

    @Query("SELECT COUNT(*) FROM patient_medicine_issue " +
           "WHERE (:patientId::uuid IS NULL OR patient_id = :patientId::uuid) " +
           "AND (:startDate::date IS NULL OR issue_date >= :startDate) " +
           "AND (:endDate::date IS NULL OR issue_date <= :endDate) " +
           "AND is_delete = false")
    Mono<Long> countSearchIssues(UUID patientId, LocalDate startDate, LocalDate endDate);
}

