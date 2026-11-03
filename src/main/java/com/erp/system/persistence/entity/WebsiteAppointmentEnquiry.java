package com.erp.system.persistence.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Table("website_appointment_enquiries")
public class WebsiteAppointmentEnquiry implements Persistable<UUID> {

    @Id
    @Column("id")
    private UUID id;

    @Column("name")
    private String name;

    @Column("phone_number")
    private String phoneNumber;

    @Column("appointment_date")
    private LocalDate appointmentDate;

    @Column("preferred_time")
    private String preferredTime;

    @Column("service")
    private String service;

    @Column("message")
    private String message;

    @Column("source")
    private String source;

    @Column("status")
    private String status;

    @Column("whatsapp_status")
    private String whatsappStatus;

    @Column("created_at")
    private LocalDateTime createdAt;

    @Column("updated_at")
    private LocalDateTime updatedAt;

    @Transient
    @Builder.Default
    private boolean isNew = false;

    @Override
    public boolean isNew() {
        return this.isNew || this.id == null;
    }
}
