package com.erp.system.payload.request;

import lombok.AllArgsConstructor;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SendMailRequest {

    private String toMail;
    private String subject;
    private String content;

}
