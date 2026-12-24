package com.example.gym_management_system.Payment.service;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gym_management_system.Common.enums.DerivedPaymentStatus;
import com.example.gym_management_system.Common.enums.GymRoles;
import com.example.gym_management_system.Common.enums.MembershipStatus;
import com.example.gym_management_system.Common.enums.PaymentMethod;
import com.example.gym_management_system.Common.enums.PaymentRecordStatus;
import com.example.gym_management_system.Gym.entity.GymUser;
import com.example.gym_management_system.Gym.repository.GymUserRepository;
import com.example.gym_management_system.Membership.entity.MemberMembership;
import com.example.gym_management_system.Membership.repository.MemberMembershipRepository;
import com.example.gym_management_system.Payment.dto.PaymentResponse;
import com.example.gym_management_system.Payment.dto.PaymentSummary;
import com.example.gym_management_system.Payment.dto.RecordPaymentRequest;
import com.example.gym_management_system.Payment.entity.Payment;
import com.example.gym_management_system.Payment.repository.PaymentRepository;
import com.example.gym_management_system.User.Entity.User;

@Service
public class PaymentService {

    private static final EnumSet<MembershipStatus> PAYABLE_STATUSES =
            EnumSet.of(MembershipStatus.ACTIVE, MembershipStatus.FROZEN);

    private final PaymentRepository paymentRepository;
    private final MemberMembershipRepository membershipRepository;
    private final GymUserRepository gymUserRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            MemberMembershipRepository membershipRepository,
            GymUserRepository gymUserRepository) {
        this.paymentRepository = paymentRepository;
        this.membershipRepository = membershipRepository;
        this.gymUserRepository = gymUserRepository;
    }

    @Transactional
    public PaymentResponse recordPayment(RecordPaymentRequest request, User currentUser) {
        MemberMembership membership = membershipRepository.findById(request.getMembershipId())
                .orElseThrow(() -> new IllegalArgumentException("Membership not found"));

        requireOwnerOrManager(membership.getGym().getGymId(), currentUser);

        Payment payment = recordPaymentForMembership(
                membership,
                request.getAmount(),
                request.getPaymentMethod(),
                request.getTransactionReference(),
                request.getRemarks(),
                currentUser);

        PaymentResponse response = toResponse(payment);
        response.setMembershipPaymentSummary(getSummary(membership));
        return response;
    }

    /**
     * Used by MembershipService after creating/renewing a membership (same transaction).
     * Caller must already have performed auth checks.
     */
    @Transactional
    public Payment recordPaymentForMembership(
            MemberMembership membership,
            BigDecimal amount,
            PaymentMethod paymentMethod,
            String transactionReference,
            String remarks,
            User receivedBy) {

        if (membership.getMembershipId() == null) {
            throw new IllegalArgumentException("Membership must be saved before recording payment");
        }

        if (!PAYABLE_STATUSES.contains(membership.getStatus())) {
            throw new IllegalArgumentException(
                    "Payments are only allowed for ACTIVE or FROZEN memberships");
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero");
        }

        PaymentSummary summary = getSummary(membership);
        if (amount.compareTo(summary.getDueAmount()) > 0) {
            throw new IllegalArgumentException(
                    "Payment amount exceeds due amount (" + summary.getDueAmount() + ")");
        }

        Payment payment = new Payment();
        payment.setGym(membership.getGym());
        payment.setBranch(membership.getBranch());
        payment.setMembership(membership);
        payment.setMember(membership.getMember());
        payment.setAmount(amount);
        payment.setPaymentMethod(paymentMethod);
        payment.setTransactionReference(transactionReference);
        payment.setRemarks(remarks);
        payment.setPaymentStatus(PaymentRecordStatus.SUCCESS);
        payment.setReceivedBy(receivedBy);

        return paymentRepository.save(payment);
    }

    @Transactional(readOnly = true)
    public PaymentSummary getSummary(MemberMembership membership) {
        BigDecimal paid = paymentRepository.sumAmountByMembershipIdAndPaymentStatus(
                membership.getMembershipId(), PaymentRecordStatus.SUCCESS);
        if (paid == null) {
            paid = BigDecimal.ZERO;
        }
        BigDecimal finalAmount = membership.getFinalAmount();
        BigDecimal due = finalAmount.subtract(paid);
        if (due.compareTo(BigDecimal.ZERO) < 0) {
            due = BigDecimal.ZERO;
        }

        DerivedPaymentStatus status;
        if (paid.compareTo(BigDecimal.ZERO) == 0) {
            status = DerivedPaymentStatus.UNPAID;
        } else if (paid.compareTo(finalAmount) < 0) {
            status = DerivedPaymentStatus.PARTIALLY_PAID;
        } else {
            status = DerivedPaymentStatus.PAID;
        }

        return new PaymentSummary(paid, due, status);
    }

    @Transactional(readOnly = true)
    public PaymentSummary getSummary(UUID membershipId) {
        MemberMembership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new IllegalArgumentException("Membership not found"));
        return getSummary(membership);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> listByMembership(UUID membershipId, User currentUser) {
        MemberMembership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new IllegalArgumentException("Membership not found"));
        requireOwnerOrManager(membership.getGym().getGymId(), currentUser);

        return paymentRepository
                .findByMembership_MembershipIdOrderByPaymentDateDesc(membershipId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> listByMember(UUID memberId, UUID gymId, User currentUser) {
        requireOwnerOrManager(gymId, currentUser);
        return paymentRepository.findByMember_MemberIdOrderByPaymentDateDesc(memberId)
                .stream()
                .filter(p -> p.getGym().getGymId().equals(gymId))
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PaymentResponse get(UUID paymentId, User currentUser) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found"));
        requireOwnerOrManager(payment.getGym().getGymId(), currentUser);
        PaymentResponse response = toResponse(payment);
        response.setMembershipPaymentSummary(getSummary(payment.getMembership()));
        return response;
    }

    private void requireOwnerOrManager(UUID gymId, User currentUser) {
        GymUser gymUser = gymUserRepository
                .findByGym_GymIdAndUser_UserIdAndStatus(
                        gymId, currentUser.getUserId(), "ACTIVE")
                .orElseThrow(() -> new IllegalArgumentException(
                        "You do not belong to this gym"));

        if (gymUser.getRole() != GymRoles.OWNER
                && gymUser.getRole() != GymRoles.MANAGER) {
            throw new IllegalArgumentException(
                    "Only OWNER or MANAGER can manage payments");
        }
    }

    private PaymentResponse toResponse(Payment payment) {
        PaymentResponse response = new PaymentResponse();
        response.setPaymentId(payment.getPaymentId());
        response.setGymId(payment.getGym().getGymId());
        response.setBranchId(payment.getBranch().getBranchId());
        response.setMembershipId(payment.getMembership().getMembershipId());
        response.setMemberId(payment.getMember().getMemberId());
        response.setAmount(payment.getAmount());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setPaymentDate(payment.getPaymentDate());
        response.setTransactionReference(payment.getTransactionReference());
        response.setPaymentStatus(payment.getPaymentStatus());
        if (payment.getReceivedBy() != null) {
            response.setReceivedBy(payment.getReceivedBy().getUserId());
        }
        response.setRemarks(payment.getRemarks());
        return response;
    }
}
