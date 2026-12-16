package com.example.gym_management_system.Auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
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

    public EmailService(JavaMailSender mailSender, @Value("${app.mail.from}") String from, @Value("${app.mail.brand-name}") String brandName) {
        this.mailSender = mailSender;
        this.from = from;
        this.brandName = brandName;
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
            helper.setText(html, true); // true = HTML
            mailSender.send(message);
        } catch (MessagingException ex) {
            throw new IllegalStateException("Failed to send password reset email", ex);
        }
    }
    
}
