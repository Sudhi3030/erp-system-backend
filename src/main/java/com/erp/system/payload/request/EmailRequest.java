package com.erp.system.payload.request;

import lombok.AllArgsConstructor;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EmailRequest {

    private String fromMail;
    private String toMail;
    private String subject;
    private String templateName;
    private String templatePath;
    private Map<String, Object> variables;

}
