package com.erp.system.payload.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class UpdateEnquiryStatusRequest {

    @NotBlank(message = "Status is required")
    private String status;
}
