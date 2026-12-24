package com.example.gym_management_system.Payment.dto;

import java.math.BigDecimal;

import com.example.gym_management_system.Common.enums.DerivedPaymentStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class PaymentSummary {

    private BigDecimal paidAmount;
    private BigDecimal dueAmount;
    private DerivedPaymentStatus paymentStatus;
}
