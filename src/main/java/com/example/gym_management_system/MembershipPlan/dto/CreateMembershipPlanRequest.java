package com.example.gym_management_system.MembershipPlan.dto;


import com.example.gym_management_system.Common.enums.DurationUnit;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.UUID;


@Getter
@Setter
public class CreateMembershipPlanRequest {
    @NotNull
    private UUID gymId;
    /** null = available for all branches of this gym */

    private UUID branchId;
    @NotBlank
    @Size(max = 150)
    private String planName;

    @NotNull
    @Min(1)
    private Integer durationValue;

    @NotNull
    private DurationUnit durationUnit;
    
    @NotNull
    @DecimalMin("0.0")
    private BigDecimal price;

    private String description;
}