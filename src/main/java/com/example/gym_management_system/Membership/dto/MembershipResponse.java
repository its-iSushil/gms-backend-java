package com.example.gym_management_system.Membership.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import com.example.gym_management_system.Common.enums.DerivedPaymentStatus;
import com.example.gym_management_system.Common.enums.MembershipStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MembershipResponse {

    private UUID membershipId;
    private UUID gymId;
    private UUID branchId;
    private String branchName;

    private UUID memberId;
    private String memberName;

    private UUID planId;
    private String planName;

    private UUID trainerId;
    private String trainerName;

    private LocalDate startDate;
    private LocalDate endDate;

    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;

    private BigDecimal paidAmount;
    private BigDecimal dueAmount;
    private DerivedPaymentStatus paymentStatus;

    private MembershipStatus status;
    private UUID createdBy;
}
