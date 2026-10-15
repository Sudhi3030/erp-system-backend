package com.erp.system.payload.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class UserResponse {

    private UUID id;

    private String name;

    private String email;

    private String phone;

    private UUID roleId;

    private String roleName;

    private String role;

    private String photo;

    private Boolean active;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private String address;

    private String speciality;

    private String about;
}
