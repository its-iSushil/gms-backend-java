package com.example.gym_management_system.MembershipPlan.dto;

import com.example.gym_management_system.Common.enums.DurationUnit;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
public class UpdateMembershipPlanRequest {

    /** pass null to keep; use clearBranch=true to make gym-wide */
    private UUID branchId;

    private Boolean clearBranch;

    @Size(max = 150)
    private String planName;

    @Min(1)
    private Integer durationValue;

    private DurationUnit durationUnit;

    @DecimalMin("0.0")
    private BigDecimal price;

    private String description;
}