package com.example.gym_management_system.Trainer.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
public class UpdateTrainerRequest {

    private UUID branchId;

    @Size(max = 150)
    private String specialization;

    @Min(0)
    private Integer experienceYears;

    private String certification;

    private LocalDate joiningDate;
    
    @DecimalMin("0.0")
    private BigDecimal salary;
}