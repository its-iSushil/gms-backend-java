package com.example.gym_management_system.Trainer.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateTrainerRequest {
    
    @NotNull
    private UUID gymId;

    @NotNull
    private UUID branchId;

    @NotNull
    private UUID userId;

    @NotNull
    private String specialization;

    @NotNull
    private Integer experienceYears;

    @NotNull
    private String certification;

    @NotNull
    private LocalDate joiningDate;

    @NotNull
    private BigDecimal salary;
}
