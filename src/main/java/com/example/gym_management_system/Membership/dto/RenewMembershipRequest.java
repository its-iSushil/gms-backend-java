package com.example.gym_management_system.Membership.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import com.example.gym_management_system.Payment.dto.InitialPaymentRequest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RenewMembershipRequest {

    /** Defaults to previous membership plan when null. */
    private UUID planId;

    /** Defaults to previous.endDate + 1 day when null. */
    private LocalDate startDate;

    @DecimalMin("0.0")
    private BigDecimal discountAmount;

    private UUID trainerId;

    @NotNull
    @Valid
    private InitialPaymentRequest initialPayment;
}
