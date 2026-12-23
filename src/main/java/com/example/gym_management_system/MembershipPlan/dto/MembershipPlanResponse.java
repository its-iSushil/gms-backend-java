package com.example.gym_management_system.MembershipPlan.dto;

import com.example.gym_management_system.Common.enums.DurationUnit;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
public class MembershipPlanResponse {

    private UUID planId;
    private UUID gymId;
    private UUID branchId;
    private String branchName;
    private String planName;
    private Integer durationValue;
    private DurationUnit durationUnit;
    private BigDecimal price;
    private String description;
    private boolean active;
}