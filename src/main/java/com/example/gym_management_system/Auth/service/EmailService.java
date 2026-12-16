package com.example.gym_management_system.Auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;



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

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(toEmail);
        message.setSubject("Password Reset OTP");
        message.setText("""
                Hello %s,
                We received a request to reset your %s password. Use the code below to continue:
                %s
                This code is valid for 10 minutes. If you didn't request this, please ignore this email. Your password will remain unchanged.
                Regards,
                %s Support Team
                """.formatted(firstName, brandName, otpCode, brandName));
                
        mailSender.send(message);

    }
    
}
