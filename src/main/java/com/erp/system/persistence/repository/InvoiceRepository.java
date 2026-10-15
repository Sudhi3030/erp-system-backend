package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.InvoiceEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

import java.util.UUID;

@Repository
public interface InvoiceRepository extends ReactiveCrudRepository<InvoiceEntity, UUID> {
    Flux<InvoiceEntity> findByIsDeleteFalseOrderByIssueDateDesc();
}