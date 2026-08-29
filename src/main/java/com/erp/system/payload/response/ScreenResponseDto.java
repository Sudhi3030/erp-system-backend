package com.erp.system.payload.response;

import com.erp.system.persistence.entity.PermissionsEntity;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class ScreenResponseDto {

    private UUID uuid;
    private String screenName;
    private String description;
    private List<PermissionsEntity> permissions;
}
