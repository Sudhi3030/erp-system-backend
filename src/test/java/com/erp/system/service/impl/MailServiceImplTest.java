package com.erp.system.service.impl;

import com.erp.system.payload.request.EmailRequest;
import com.erp.system.payload.request.FileAttachment;
import com.erp.system.payload.request.SendMailRequest;
import org.apache.velocity.app.VelocityEngine;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MailServiceImplTest {

    @Autowired
    private MailServiceImpl mailService;

    @Autowired
    private VelocityEngine velocityEngine;

    @Test
    void testRenderTemplate() {
        Map<String, Object> variables = new HashMap<>();
        variables.put("title", "Check Up");
        variables.put("date", "2026-08-30");
        variables.put("description", "Routine medical check up");

        String htmlContent = mailService.renderTemplate("schedule-reminder", variables);

        assertNotNull(htmlContent);
        assertTrue(htmlContent.contains("PetZone"));
        assertTrue(htmlContent.contains("Check Up"));
        assertTrue(htmlContent.contains("2026-08-30"));
        assertTrue(htmlContent.contains("Routine medical check up"));
    }

    @Test
    void testSendEmailWithTemplates() {
        Map<String, Object> variables = new HashMap<>();
        variables.put("vaccineName", "Rabies");
        variables.put("dueDate", "2026-09-15");

        EmailRequest request = new EmailRequest();
        request.setToMail("test@example.com");
        request.setSubject("Vaccination Reminder");
        request.setTemplateName("vaccination-reminder");
        request.setVariables(variables);

        StepVerifier.create(mailService.sendEmail(request))
                .verifyComplete();
    }

    @Test
    void testSendEmailWithAttachments() {
        SendMailRequest request = new SendMailRequest();
        request.setToMail("test@example.com");
        request.setSubject("Reports");
        request.setContent("Please find the attachment");

        FileAttachment attachment = new FileAttachment("report.txt", "Hello World".getBytes());

        StepVerifier.create(mailService.sendEmailWithAttachments(request, List.of(attachment)))
                .verifyComplete();
    }
}
