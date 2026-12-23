package com.example.gym_management_system.Auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final String from;
    private final String brandName;
    private final String frontendBaseUrl;

    public EmailService(
            JavaMailSender mailSender,
            @Value("${app.mail.from}") String from,
            @Value("${app.mail.brand-name}") String brandName,
            @Value("${app.frontend-base-url:http://localhost:3000}") String frontendBaseUrl) {
        this.mailSender = mailSender;
        this.from = from;
        this.brandName = brandName;
        this.frontendBaseUrl = frontendBaseUrl.endsWith("/")
                ? frontendBaseUrl.substring(0, frontendBaseUrl.length() - 1)
                : frontendBaseUrl;
    }

    public void sendPasswordResetOtp(String toEmail, String firstName, String otpCode) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
            helper.setFrom(from);
            helper.setTo(toEmail);
            helper.setSubject("Your " + brandName + " password reset code: " + otpCode);
            String html = """
                    <p>Hello %s,</p>
                    <p>We received a request to reset your %s password. Use the code below to continue:</p>
                    <p><strong style="font-size:20px;letter-spacing:2px;">%s</strong></p>
                    <p>This code is valid for 10 minutes. If you didn't request this, please ignore this email. Your password will remain unchanged.</p>
                    <p>Regards,<br>%s Support Team</p>
                    """.formatted(firstName, brandName, otpCode, brandName);
            helper.setText(html, true);
            mailSender.send(message);
        } catch (MessagingException ex) {
            throw new IllegalStateException("Failed to send password reset email", ex);
        }
    }

    public void sendOwnerInvite(String toEmail, String firstName, String gymName, String rawToken, long expiryHours) {
        String link = frontendBaseUrl + "/set-password?token=" + rawToken;
        String subject = "You're invited to manage " + gymName + " on " + brandName;
        String html = """
                <p>Hello %s,</p>
                <p>Your gym <strong>%s</strong> has been created on %s. Click the link below to set your password and activate your OWNER account:</p>
                <p><a href="%s">Set your password</a></p>
                <p>This invite expires in %d hours. If you did not expect this email, you can ignore it.</p>
                <p>Regards,<br>%s Support Team</p>
                """.formatted(firstName, gymName, brandName, link, expiryHours, brandName);
        sendHtml(toEmail, subject, html);
    }

    public void sendUserInvite(String toEmail, String firstName, String rawToken, long expiryHours) {
        String link = frontendBaseUrl + "/set-password?token=" + rawToken;
        String subject = "You're invited to " + brandName;
        String html = """
                <p>Hello %s,</p>
                <p>An account has been created for you on %s. Click the link below to set your password and activate your account:</p>
                <p><a href="%s">Set your password</a></p>
                <p>This invite expires in %d hours. If you did not expect this email, you can ignore it.</p>
                <p>Regards,<br>%s Support Team</p>
                """.formatted(firstName, brandName, link, expiryHours, brandName);
        sendHtml(toEmail, subject, html);
    }

    private void sendHtml(String toEmail, String subject, String html) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
            helper.setFrom(from);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(message);
        } catch (MessagingException ex) {
            throw new IllegalStateException("Failed to send email", ex);
        }
    }
}
