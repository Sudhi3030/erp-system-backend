package com.erp.system.service.impl;

import com.erp.system.payload.request.EmailRequest;
import com.erp.system.payload.request.FileAttachment;
import com.erp.system.payload.request.SendMailRequest;
import jakarta.mail.internet.MimeMessage;
import org.apache.velocity.app.VelocityEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import reactor.test.StepVerifier;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

@SpringBootTest
class MailServiceImplTest {

    @Autowired
    private MailServiceImpl mailService;

    @Autowired
    private VelocityEngine velocityEngine;

    @MockBean
    private JavaMailSender mailSender;

    @BeforeEach
    void setUp() {
        JavaMailSenderImpl senderImpl = new JavaMailSenderImpl();
        Mockito.when(mailSender.createMimeMessage()).thenAnswer(invocation -> senderImpl.createMimeMessage());
        Mockito.doNothing().when(mailSender).send(any(MimeMessage.class));
        Mockito.doNothing().when(mailSender).send(any(SimpleMailMessage.class));
    }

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
    void testRenderUserWelcomeTemplate() {
        Map<String, Object> variables = new HashMap<>();
        variables.put("name", "Dr. John Doe");
        variables.put("email", "john.doe@example.com");
        variables.put("role", "DOCTOR");
        variables.put("password", "Doctor@123");
        variables.put("loginUrl", "http://localhost:3000/login");

        String htmlContent = mailService.renderTemplate("user-welcome", variables);

        assertNotNull(htmlContent);
        assertTrue(htmlContent.contains("ERP System"));
        assertTrue(htmlContent.contains("Dr. John Doe"));
        assertTrue(htmlContent.contains("john.doe@example.com"));
        assertTrue(htmlContent.contains("DOCTOR"));
        assertTrue(htmlContent.contains("Doctor@123"));
        assertTrue(htmlContent.contains("http://localhost:3000/login"));
    }

    @Test
    void testSendUserWelcomeEmail() {
        StepVerifier.create(mailService.sendUserWelcomeEmail(
                        "user@example.com",
                        "John Doe",
                        "DOCTOR",
                        "TempPassword123"
                ))
                .verifyComplete();

        Mockito.verify(mailSender, Mockito.atLeastOnce()).send(any(MimeMessage.class));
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

        Mockito.verify(mailSender).send(any(MimeMessage.class));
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

        Mockito.verify(mailSender).send(any(MimeMessage.class));
    }
}
