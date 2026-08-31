package com.erp.system.payload.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class PackageResponse {

    private UUID uuid;
    private String packageName;
    private BigDecimal price;
    private Boolean active;
    private List<IncludedTherapyResponseDto> therapies;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
}
