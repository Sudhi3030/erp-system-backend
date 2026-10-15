package com.erp.system.persistence.entity;

import com.erp.system.payload.enums.AppointmentStatus;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@Table("appointment")
public class AppointmentEntity extends BasicEntity {

    @Id
    private UUID uuid;

    private UUID patientId;

    private UUID doctorId;

    private LocalDate appointmentDate;

    private LocalTime appointmentTime;

    private AppointmentStatus status;

    private String cancelReason;

    private String deleteReason;
}
