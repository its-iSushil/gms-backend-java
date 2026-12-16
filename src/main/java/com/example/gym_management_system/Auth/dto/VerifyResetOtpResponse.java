package com.example.gym_management_system.Auth.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class VerifyResetOtpResponse {
    private String resetToken;
    private String message;
}