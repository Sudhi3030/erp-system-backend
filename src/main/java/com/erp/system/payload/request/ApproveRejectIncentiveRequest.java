package com.erp.system.payload.request;

import lombok.*;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class ApproveRejectIncentiveRequest {

    private String remarks;
}
