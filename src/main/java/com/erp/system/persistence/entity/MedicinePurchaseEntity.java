package com.erp.system.persistence.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(callSuper = true)
@Table("medicine_purchase")
public class MedicinePurchaseEntity extends BasicEntity {

    @Id
    private UUID uuid;

    private String supplierName;

    private String invoiceNumber;

    private LocalDate purchaseDate;

    private BigDecimal subtotal;

    private BigDecimal tax;

    private BigDecimal discount;

    private BigDecimal totalAmount;

    private String paymentStatus;

    private String notes;
}

