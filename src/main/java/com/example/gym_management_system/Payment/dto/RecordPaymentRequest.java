package com.example.gym_management_system.Payment.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.example.gym_management_system.Common.enums.PaymentMethod;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RecordPaymentRequest {

    @NotNull
    private UUID membershipId;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal amount;

    @NotNull
    private PaymentMethod paymentMethod;

    @Size(max = 150)
    private String transactionReference;

    private String remarks;
}
