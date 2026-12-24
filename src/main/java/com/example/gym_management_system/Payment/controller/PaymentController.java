package com.example.gym_management_system.Payment.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.gym_management_system.Payment.dto.PaymentResponse;
import com.example.gym_management_system.Payment.dto.RecordPaymentRequest;
import com.example.gym_management_system.Payment.service.PaymentService;
import com.example.gym_management_system.User.Entity.User;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> record(
            @Valid @RequestBody RecordPaymentRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentService.recordPayment(request, currentUser));
    }

    @GetMapping
    public ResponseEntity<List<PaymentResponse>> list(
            @RequestParam(required = false) UUID membershipId,
            @RequestParam(required = false) UUID memberId,
            @RequestParam(required = false) UUID gymId,
            @AuthenticationPrincipal User currentUser) {

        if (membershipId != null) {
            return ResponseEntity.ok(paymentService.listByMembership(membershipId, currentUser));
        }
        if (memberId != null) {
            if (gymId == null) {
                throw new IllegalArgumentException("gymId is required when filtering by memberId");
            }
            return ResponseEntity.ok(paymentService.listByMember(memberId, gymId, currentUser));
        }
        throw new IllegalArgumentException("Provide membershipId or memberId (with gymId)");
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponse> get(
            @PathVariable UUID paymentId,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(paymentService.get(paymentId, currentUser));
    }
}
