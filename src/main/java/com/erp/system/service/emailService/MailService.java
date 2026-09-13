package com.erp.system.service.emailService;

import com.erp.system.payload.request.EmailRequest;
import com.erp.system.payload.request.FileAttachment;
import com.erp.system.payload.request.SendMailRequest;
import reactor.core.publisher.Mono;

import java.util.List;

public interface MailService {
    Mono<Void> sendEmail(String toEmail, String subject, String body);
    Mono<Void> sendPasswordResetEmail(String toEmail, String token);
    Mono<Void> sendEmail(EmailRequest emailRequest);
    Mono<Void> sendEmailWithAttachments(SendMailRequest request, List<FileAttachment> attachments);
    Mono<Void> sendUserWelcomeEmail(String toEmail, String name, String roleName, String password);
}

