package com.erp.system.persistence.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@Table("follow_ups")
public class FollowUpEntity extends BasicEntity {

    @Id
    private UUID uuid;

    private LocalDate dueDate;

    private UUID patientId;

    private String patientName;

    private UUID doctorId;

    private String doctorName;

    private String type;

    private String priority;

    private String status;

    private String description;

    private Boolean active;

}
