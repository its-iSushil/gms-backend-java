package com.example.gym_management_system.Auth.dto;

import java.time.Instant;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class TokenValidationResponse {
    private boolean valid;
    private boolean expired;
    private UUID userId;
    private String email;
    private Instant expiresAt;
}
