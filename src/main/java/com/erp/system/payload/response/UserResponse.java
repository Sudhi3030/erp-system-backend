package com.erp.system.payload.response;

import com.erp.system.persistence.entity.Role;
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

    private Role role;

    private String photo;

    private Boolean active;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
