package com.erp.system.payload.response;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class WebsiteAppointmentEnquiryResponse {

    private UUID id;

    private String name;

    private String phoneNumber;

    private LocalDate appointmentDate;

    private String preferredTime;

    private String service;

    private String message;

    private String source;

    private String status;

    private String whatsappStatus;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
