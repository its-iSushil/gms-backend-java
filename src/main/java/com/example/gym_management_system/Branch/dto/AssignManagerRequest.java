package com.example.gym_management_system.Branch.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AssignManagerRequest {
    
    @NotNull
    private UUID managerUserId;
}
