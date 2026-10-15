package com.erp.system.payload.request;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdatePayrollStatusRequest {

    private UUID uuid;
    private String status; // 'Pending Review', 'Approved', 'Paid'

    private UUID userId;
}
