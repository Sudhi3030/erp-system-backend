package com.erp.system.service.emailService.impl;

import com.erp.system.payload.request.EmailRequest;
import com.erp.system.payload.request.FileAttachment;
import com.erp.system.payload.request.SendMailRequest;
import com.erp.system.service.emailService.MailService;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.io.StringWriter;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class MailServiceImpl implements MailService {

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Autowired
    private VelocityEngine velocityEngine;

    @org.springframework.beans.factory.annotation.Value("${spring.mail.username:noreply@erp-systems.com}")
    private String fromEmail;

    @org.springframework.beans.factory.annotation.Value("${app.base-url:https://aim-nature-cure.vercel.app/}")
    private String baseUrl;

    @jakarta.annotation.PostConstruct
    public void init() {
        if (mailSender instanceof org.springframework.mail.javamail.JavaMailSenderImpl impl) {
            if (impl.getPassword() != null) {
                impl.setPassword(impl.getPassword().replaceAll("\\s+", ""));
            }
            if (impl.getUsername() != null) {
                impl.setUsername(impl.getUsername().trim());
            }
        }
    }

    private String getFromEmail() {
        if (fromEmail != null && !fromEmail.trim().isEmpty()) {
            return fromEmail.trim();
        }
        return "noreply@erp-systems.com";
    }

    private String getCleanBaseUrl() {
        if (baseUrl == null || baseUrl.trim().isEmpty()) {
            return "https://aim-nature-cure.vercel.app";
        }
        String trimmed = baseUrl.trim();
        return trimmed.endsWith("/") ? trimmed.substring(0, trimmed.length() - 1) : trimmed;
    }

    private boolean isAuthenticationError(Throwable t) {
        if (t == null) {
            return false;
        }
        if (t instanceof org.springframework.mail.MailAuthenticationException
                || t instanceof jakarta.mail.AuthenticationFailedException) {
            return true;
        }
        String msg = t.getMessage();
        if (msg != null) {
            String lower = msg.toLowerCase();
            if (lower.contains("authentication") || lower.contains("535") || lower.contains("username and password not accepted")) {
                return true;
            }
        }
        return isAuthenticationError(t.getCause());
    }

    @Override
    public Mono<Void> sendEmail(String toEmail, String subject, String body) {
        return Mono.fromRunnable(() -> {
            log.info("Preparing to send email to: {} with subject: {}", toEmail, subject);
            if (mailSender != null) {
                try {
                    SimpleMailMessage message = new SimpleMailMessage();
                    message.setFrom(getFromEmail());
                    message.setTo(toEmail);
                    message.setSubject(subject);
                    message.setText(body);
                    mailSender.send(message);
                    log.info("Email sent successfully to {}", toEmail);
                } catch (Exception e) {
                    if (isAuthenticationError(e)) {
                        log.error("Failed to send email to {} via SMTP: Authentication failed. Please configure SPRING_MAIL_PASSWORD.", toEmail);
                    } else {
                        log.error("Failed to send email to {} via SMTP: {}", toEmail, e.getMessage());
                    }
                }
            } else {
                log.warn("JavaMailSender is not configured. Logged content instead:\nSubject: {}\nBody: {}", subject, body);
            }
        }).subscribeOn(Schedulers.boundedElastic()).then();
    }

    @Override
    public Mono<Void> sendPasswordResetEmail(String toEmail, String token) {
        String resetUrl = getCleanBaseUrl() + "/reset-password?token=" + token;
        String subject = "Password Reset Request";
        String body = "Click the following link to reset your password:\n" + resetUrl;
        return sendEmail(toEmail, subject, body);
    }

    public String renderTemplate(String templateName, Map<String, Object> variables) {
        VelocityContext context = new VelocityContext();
        if (variables != null) {
            variables.forEach(context::put);
        }

        StringWriter writer = new StringWriter();

        // Notice .html instead of .vm
        String templatePath = "Templates/" + templateName + ".html";

        velocityEngine.mergeTemplate(templatePath, "UTF-8", context, writer);

        return writer.toString();
    }

    @Override
    public Mono<Void> sendEmail(EmailRequest emailRequest) {
        return Mono.fromRunnable(() -> {
            try {
                String htmlContent = renderTemplate(emailRequest.getTemplateName(), emailRequest.getVariables());

                if (mailSender != null) {
                    MimeMessage message = mailSender.createMimeMessage();
                    MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

                    helper.setFrom(getFromEmail());
                    helper.setTo(emailRequest.getToMail());
                    helper.setSubject(emailRequest.getSubject());
                    helper.setText(htmlContent, true);

                    mailSender.send(message);
                    log.info("Email sent successfully to {}", emailRequest.getToMail());
                } else {
                    log.warn("JavaMailSender is not configured. Logged rendered template email content instead:\nTo: {}\nSubject: {}\nContent:\n{}",
                            emailRequest.getToMail(), emailRequest.getSubject(), htmlContent);
                }
            } catch (Exception e) {
                if (isAuthenticationError(e)) {
                    log.error("Failed to send email to {}: SMTP Authentication failed. Please configure SPRING_MAIL_PASSWORD.", emailRequest.getToMail());
                } else {
                    log.error("Email failed: {}", e.getMessage(), e);
                }
                throw new RuntimeException("Email failed: " + e.getMessage());
            }
        }).subscribeOn(Schedulers.boundedElastic()).then();
    }

    @Override
    public Mono<Void> sendEmailWithAttachments(SendMailRequest request, List<FileAttachment> attachments) {
        return Mono.fromRunnable(() -> {
            try {
                if (mailSender != null) {
                    MimeMessage message = mailSender.createMimeMessage();
                    MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

                    helper.setFrom(getFromEmail());
                    helper.setTo(request.getToMail());
                    helper.setSubject(request.getSubject());
                    helper.setText(request.getContent(), true);

                    if (attachments != null) {
                        for (FileAttachment attachment : attachments) {
                            helper.addAttachment(attachment.getFilename(), new ByteArrayResource(attachment.getBytes()));
                        }
                    }

                    mailSender.send(message);
                    log.info("Email with attachments sent successfully to {}", request.getToMail());
                } else {
                    log.warn("JavaMailSender is not configured. Logged email with attachments content instead:\nTo: {}\nSubject: {}\nContent:\n{}\nAttachments: {}",
                            request.getToMail(), request.getSubject(), request.getContent(),
                            attachments != null ? attachments.stream().map(FileAttachment::getFilename).toList() : "None");
                }
            } catch (Exception e) {
                if (isAuthenticationError(e)) {
                    log.error("Failed to send email with attachments to {}: SMTP Authentication failed. Please configure SPRING_MAIL_PASSWORD.", request.getToMail());
                } else {
                    log.error("Email with attachments failed: {}", e.getMessage(), e);
                }
                throw new RuntimeException("Email with attachments failed: " + e.getMessage());
            }
        }).subscribeOn(Schedulers.boundedElastic()).then();
    }

    @Override
    public Mono<Void> sendUserWelcomeEmail(String toEmail, String name, String roleName, String password) {
        return Mono.fromRunnable(() -> {
            String loginUrl = getCleanBaseUrl() + "/login";
            try {
                Map<String, Object> variables = new java.util.HashMap<>();
                variables.put("name", name != null ? name : "User");
                variables.put("email", toEmail);
                variables.put("role", roleName != null ? roleName : "Staff");
                variables.put("password", password != null ? password : "Set by Administrator");
                variables.put("loginUrl", loginUrl);

                String htmlContent = renderTemplate("user-welcome", variables);

                if (mailSender != null) {
                    MimeMessage message = mailSender.createMimeMessage();
                    MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

                    helper.setFrom(getFromEmail());
                    helper.setTo(toEmail);
                    helper.setSubject("Welcome to ERP System - Account Created");
                    helper.setText(htmlContent, true);

                    mailSender.send(message);
                    log.info("Welcome email sent successfully to {}", toEmail);
                } else {
                    log.warn("JavaMailSender is not configured. Logged welcome email content instead:\nTo: {}\nContent:\n{}",
                            toEmail, htmlContent);
                }
            } catch (Exception e) {
                if (isAuthenticationError(e)) {
                    log.error("Failed to send welcome email to {}: SMTP Authentication failed. Please configure SPRING_MAIL_PASSWORD (Google App Password).", toEmail);
                    return;
                }
                log.error("Failed to send HTML welcome email to {}: {}, attempting fallback simple email", toEmail, e.getMessage());
                String fallbackBody = "Dear " + (name != null ? name : "User") + ",\n\n" +
                        "Your ERP System account has been created successfully.\n\n" +
                        "Email: " + toEmail + "\n" +
                        "Role: " + (roleName != null ? roleName : "Staff") + "\n" +
                        "Password: " + (password != null ? password : "Set by Administrator") + "\n\n" +
                        "Please login at " + loginUrl + " and change your password.\n\n" +
                        "Regards,\nERP Administration Team";
                if (mailSender != null) {
                    try {
                        SimpleMailMessage message = new SimpleMailMessage();
                        message.setFrom(getFromEmail());
                        message.setTo(toEmail);
                        message.setSubject("Welcome to ERP System - Account Created");
                        message.setText(fallbackBody);
                        mailSender.send(message);
                        log.info("Fallback welcome email sent successfully to {}", toEmail);
                    } catch (Exception ex) {
                        log.error("Fallback welcome email also failed for {}: {}", toEmail, ex.getMessage());
                    }
                } else {
                    log.warn("JavaMailSender is not configured. Logged fallback welcome email:\n{}", fallbackBody);
                }
            }
        }).subscribeOn(Schedulers.boundedElastic()).then();
    }
}

