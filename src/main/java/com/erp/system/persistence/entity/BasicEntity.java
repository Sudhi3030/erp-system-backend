package com.erp.system.persistence.entity;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
public class BasicEntity {

    private Boolean active = true;

    private Boolean isDelete = false;

    private UUID createdBy;

    private UUID modifiedBy;

    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime modifiedAt = LocalDateTime.now();

    private UUID userId;
}
