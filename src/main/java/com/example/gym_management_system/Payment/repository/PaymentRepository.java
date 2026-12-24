package com.example.gym_management_system.Payment.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.gym_management_system.Common.enums.PaymentRecordStatus;
import com.example.gym_management_system.Payment.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    @Query("""
            select coalesce(sum(p.amount), 0)
            from Payment p
            where p.membership.membershipId = :membershipId
              and p.paymentStatus = :status
            """)
    BigDecimal sumAmountByMembershipIdAndPaymentStatus(
            @Param("membershipId") UUID membershipId,
            @Param("status") PaymentRecordStatus status);

    List<Payment> findByMembership_MembershipIdOrderByPaymentDateDesc(UUID membershipId);

    List<Payment> findByMember_MemberIdOrderByPaymentDateDesc(UUID memberId);

    List<Payment> findByGym_GymIdOrderByPaymentDateDesc(UUID gymId);
}
