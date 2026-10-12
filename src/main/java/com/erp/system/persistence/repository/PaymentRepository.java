package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.PaymentEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

import java.util.UUID;

@Repository
public interface PaymentRepository extends ReactiveCrudRepository<PaymentEntity, UUID> {
    Flux<PaymentEntity> findByInvoiceIdAndIsDeleteFalse(UUID invoiceId);
    Flux<PaymentEntity> findByIsDeleteFalseOrderByPaymentDateDesc();
}