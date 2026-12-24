package com.example.gym_management_system.Staff.dto;

import java.time.LocalDate;
import java.util.UUID;

import com.example.gym_management_system.Common.enums.StaffOperation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateStaffRequest {

    @NotNull
    private UUID gymId;

    @NotNull
    private UUID branchId;

    @NotBlank
    @Size(max = 100)
    private String firstName;

    @NotBlank
    @Size(max = 100)
    private String lastName;

    @NotBlank
    @Size(max = 20)
    private String phoneNumber;

    @Size(max = 150)
    private String email;

    @NotNull
    private StaffOperation operation;

    private LocalDate joiningDate;

    private String notes;
}
