package com.example.gym_management_system.Member.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateMemberStatusRequest {

    @NotBlank
    @Pattern(regexp = "ACTIVE|INACTIVE")
    private String status;
}
