package com.erp.system.payload.response;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class DoctorDropdownResponse {
    private UUID uuid;
    private String name;
}
