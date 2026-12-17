package com.example.gym_management_system.Auth.dto;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthResponse {

    private UUID userID;
    private String email;
    private String firstName;
    private String lastName;
    private String accessToken;
    private String refreshToken;
    private String tokenType = "Bearer";
    private String platformRole;
    private UUID gymId;
    private String gymRole;
    private String status;

    public AuthResponse() {
    }

    public AuthResponse(UUID userId, String email, String firstName, String lastName,
            String accessToken, String refreshToken) {
        this.userID = userId;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
    }
}
