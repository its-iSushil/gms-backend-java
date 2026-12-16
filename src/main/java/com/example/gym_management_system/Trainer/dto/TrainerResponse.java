package com.example.gym_management_system.Trainer.dto;


import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
public class TrainerResponse {
    
    private UUID trainerId;

    private UUID gymId;

    private UUID branchId;

    private String branchName;

    private UUID userId;

    private String firstName;

    private String lastName;

    private String email;

    private String phoneNumber;

    private String specialization;

    private Integer experienceYears;

    private String certification;

    private LocalDate joiningDate;

    private BigDecimal salary;

    private String employmentStatus;
}