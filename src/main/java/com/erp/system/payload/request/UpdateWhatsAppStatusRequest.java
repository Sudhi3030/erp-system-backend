package com.erp.system.payload.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class UpdateWhatsAppStatusRequest {

    @NotBlank(message = "WhatsApp status is required")
    private String whatsappStatus;
}
