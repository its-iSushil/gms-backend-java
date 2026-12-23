package com.example.gym_management_system.Auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ValidateTokenRequest {
    
    @NotBlank
    private String accessToken;
}
