package com.travelbooking.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String fromEmail;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendEmailWithAttachment(String to, String subject, String text, byte[] attachment, String filename) throws MessagingException {
        if (!mailEnabled) {
            log.info("Mail disabled (app.mail.enabled=false). Skipping sending to {}", to);
            return;
        }

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);
        helper.setTo(to);
        if (fromEmail != null && !fromEmail.isBlank()) {
            helper.setFrom(fromEmail);
        }
        helper.setSubject(subject);
        helper.setText(text, false);
        if (attachment != null) {
            helper.addAttachment(filename, new ByteArrayResource(attachment));
        }

        try {
            mailSender.send(message);
            log.info("Sent email to {} with subject={}", to, subject);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
            throw new MessagingException("Failed to send email", e);
        }
    }

    public void sendTestEmail(String toEmail) {
        String subject = "Test Email from Travel Booking Backend";
        String body = "This is a test email to verify SMTP configuration and ticket delivery.";
        if (!mailEnabled) {
            log.warn("Mail disabled (app.mail.enabled=false), skipping test email to {}", toEmail);
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        if (fromEmail != null && !fromEmail.isBlank()) {
            message.setFrom(fromEmail);
        }
        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
        log.info("Test email sent to {}", toEmail);
    }

    public void sendPasswordResetEmail(String toEmail, String token) {
        String resetLink = frontendUrl + "/reset-password?token=" + token;
        String subject = "Password Reset Request";
        String body = "Click the link below to reset your password:\n\n" + resetLink
                + "\n\nThis link expires in 1 hour.";

        if (mailEnabled && fromEmail != null && !fromEmail.isBlank()) {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Password reset email sent to {}", toEmail);
        } else {
            log.info("=== PASSWORD RESET EMAIL (console fallback) ===");
            log.info("To: {}", toEmail);
            log.info("Subject: {}", subject);
            log.info("Body:\n{}", body);
            log.info("===============================================");
        }
    }
}
