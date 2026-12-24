package com.example.gym_management_system.Payment.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import com.example.gym_management_system.Common.enums.PaymentMethod;
import com.example.gym_management_system.Common.enums.PaymentRecordStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentResponse {

    private UUID paymentId;
    private UUID gymId;
    private UUID branchId;
    private UUID membershipId;
    private UUID memberId;
    private BigDecimal amount;
    private PaymentMethod paymentMethod;
    private OffsetDateTime paymentDate;
    private String transactionReference;
    private PaymentRecordStatus paymentStatus;
    private UUID receivedBy;
    private String remarks;

    private PaymentSummary membershipPaymentSummary;
}
