package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.MedicinePurchaseEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.UUID;

@Repository
public interface MedicinePurchaseRepository extends R2dbcRepository<MedicinePurchaseEntity, UUID> {

    Mono<MedicinePurchaseEntity> findByUuidAndIsDeleteFalse(UUID uuid);

    Mono<Boolean> existsByInvoiceNumberIgnoreCaseAndIsDeleteFalse(String invoiceNumber);

    @Query("SELECT * FROM medicine_purchase " +
           "WHERE (:search IS NULL OR :search = '' " +
           "OR LOWER(invoice_number) LIKE LOWER(:search) " +
           "OR LOWER(supplier_name) LIKE LOWER(:search)) " +
           "AND (:startDate::date IS NULL OR purchase_date >= :startDate) " +
           "AND (:endDate::date IS NULL OR purchase_date <= :endDate) " +
           "AND is_delete = false ORDER BY purchase_date DESC, created_at DESC LIMIT :limit OFFSET :offset")
    Flux<MedicinePurchaseEntity> searchPurchases(String search, LocalDate startDate, LocalDate endDate, int limit, long offset);

    @Query("SELECT COUNT(*) FROM medicine_purchase " +
           "WHERE (:search IS NULL OR :search = '' " +
           "OR LOWER(invoice_number) LIKE LOWER(:search) " +
           "OR LOWER(supplier_name) LIKE LOWER(:search)) " +
           "AND (:startDate::date IS NULL OR purchase_date >= :startDate) " +
           "AND (:endDate::date IS NULL OR purchase_date <= :endDate) " +
           "AND is_delete = false")
    Mono<Long> countSearchPurchases(String search, LocalDate startDate, LocalDate endDate);
}

