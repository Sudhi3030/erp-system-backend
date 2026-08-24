package com.erp.system.persistence.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Table("users")
public class User {

    @Id
    private UUID id;

    private String name;

    private String email;

    private String phone;

    private String password;

    private Role role;

    private String photo;

    private Boolean active;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
