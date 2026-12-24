package com.example.gym_management_system.Membership.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gym_management_system.Common.enums.DurationUnit;
import com.example.gym_management_system.Common.enums.GymRoles;
import com.example.gym_management_system.Common.enums.MembershipStatus;
import com.example.gym_management_system.Gym.entity.GymUser;
import com.example.gym_management_system.Gym.repository.GymUserRepository;
import com.example.gym_management_system.Member.entity.Member;
import com.example.gym_management_system.Member.repository.MemberRepository;
import com.example.gym_management_system.Membership.dto.CreateMembershipRequest;
import com.example.gym_management_system.Membership.dto.MembershipResponse;
import com.example.gym_management_system.Membership.dto.RenewMembershipRequest;
import com.example.gym_management_system.Membership.dto.UpdateMembershipStatusRequest;
import com.example.gym_management_system.Membership.entity.MemberMembership;
import com.example.gym_management_system.Membership.repository.MemberMembershipRepository;
import com.example.gym_management_system.MembershipPlan.entity.MembershipPlan;
import com.example.gym_management_system.MembershipPlan.repository.MembershipPlanRepository;
import com.example.gym_management_system.Payment.dto.InitialPaymentRequest;
import com.example.gym_management_system.Payment.dto.PaymentSummary;
import com.example.gym_management_system.Payment.service.PaymentService;
import com.example.gym_management_system.Trainer.Repository.TrainerRepository;
import com.example.gym_management_system.Trainer.entity.Trainer;
import com.example.gym_management_system.User.Entity.User;

@Service
public class MembershipService {

    private static final EnumSet<MembershipStatus> MANUAL_STATUSES =
            EnumSet.of(MembershipStatus.ACTIVE, MembershipStatus.CANCELLED, MembershipStatus.FROZEN);

    private final MemberMembershipRepository membershipRepository;
    private final MemberRepository memberRepository;
    private final MembershipPlanRepository planRepository;
    private final TrainerRepository trainerRepository;
    private final GymUserRepository gymUserRepository;
    private final PaymentService paymentService;

    public MembershipService(
            MemberMembershipRepository membershipRepository,
            MemberRepository memberRepository,
            MembershipPlanRepository planRepository,
            TrainerRepository trainerRepository,
            GymUserRepository gymUserRepository,
            PaymentService paymentService) {
        this.membershipRepository = membershipRepository;
        this.memberRepository = memberRepository;
        this.planRepository = planRepository;
        this.trainerRepository = trainerRepository;
        this.gymUserRepository = gymUserRepository;
        this.paymentService = paymentService;
    }

    @Transactional
    public MembershipResponse create(CreateMembershipRequest request, User currentUser) {
        Member member = memberRepository.findById(request.getMemberId())
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));

        requireOwnerOrManager(member.getGym().getGymId(), currentUser);

        if (membershipRepository.existsByMember_MemberIdAndStatus(
                member.getMemberId(), MembershipStatus.ACTIVE)) {
            throw new IllegalArgumentException(
                    "Member already has an ACTIVE membership; use renew instead");
        }

        MembershipPlan plan = loadActivePlan(request.getPlanId(), member);
        BigDecimal discount = request.getDiscountAmount() != null
                ? request.getDiscountAmount()
                : BigDecimal.ZERO;
        LocalDate startDate = request.getStartDate() != null
                ? request.getStartDate()
                : LocalDate.now();
        Trainer trainer = resolveTrainer(request.getTrainerId(), member.getGym().getGymId());

        MemberMembership membership = buildMembership(
                member, plan, startDate, discount, trainer, currentUser);
        membership = membershipRepository.save(membership);

        recordInitialPayment(membership, request.getInitialPayment(), currentUser);

        return toResponse(membership);
    }

    @Transactional
    public MembershipResponse renew(
            UUID membershipId, RenewMembershipRequest request, User currentUser) {

        MemberMembership previous = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new IllegalArgumentException("Membership not found"));

        requireOwnerOrManager(previous.getGym().getGymId(), currentUser);

        Member member = previous.getMember();

        UUID planId = request.getPlanId() != null
                ? request.getPlanId()
                : previous.getPlan().getPlanId();
        MembershipPlan plan = loadActivePlan(planId, member);

        BigDecimal discount = request.getDiscountAmount() != null
                ? request.getDiscountAmount()
                : BigDecimal.ZERO;

        LocalDate startDate = request.getStartDate() != null
                ? request.getStartDate()
                : previous.getEndDate().plusDays(1);

        Trainer trainer = request.getTrainerId() != null
                ? resolveTrainer(request.getTrainerId(), member.getGym().getGymId())
                : previous.getTrainer();

        // Cancel any current ACTIVE membership for this member (including previous)
        membershipRepository
                .findFirstByMember_MemberIdAndStatusOrderByCreatedAtDesc(
                        member.getMemberId(), MembershipStatus.ACTIVE)
                .ifPresent(active -> {
                    active.setStatus(MembershipStatus.CANCELLED);
                    membershipRepository.save(active);
                });

        if (previous.getStatus() == MembershipStatus.ACTIVE) {
            previous.setStatus(MembershipStatus.CANCELLED);
            membershipRepository.save(previous);
        }

        MemberMembership renewed = buildMembership(
                member, plan, startDate, discount, trainer, currentUser);
        renewed = membershipRepository.save(renewed);

        recordInitialPayment(renewed, request.getInitialPayment(), currentUser);

        return toResponse(renewed);
    }

    @Transactional(readOnly = true)
    public List<MembershipResponse> list(
            UUID gymId, UUID memberId, MembershipStatus status, User currentUser) {

        requireOwnerOrManager(gymId, currentUser);

        List<MemberMembership> memberships;
        if (memberId != null) {
            memberships = membershipRepository
                    .findByGym_GymIdAndMember_MemberIdOrderByCreatedAtDesc(gymId, memberId);
            if (status != null) {
                memberships = memberships.stream()
                        .filter(m -> m.getStatus() == status)
                        .toList();
            }
        } else if (status != null) {
            memberships = membershipRepository
                    .findByGym_GymIdAndStatusOrderByEndDateAsc(gymId, status);
        } else {
            memberships = membershipRepository.findByGym_GymIdOrderByCreatedAtDesc(gymId);
        }

        return memberships.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public MembershipResponse get(UUID membershipId, User currentUser) {
        MemberMembership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new IllegalArgumentException("Membership not found"));
        requireOwnerOrManager(membership.getGym().getGymId(), currentUser);
        return toResponse(membership);
    }

    @Transactional
    public MembershipResponse updateStatus(
            UUID membershipId, UpdateMembershipStatusRequest request, User currentUser) {

        if (!MANUAL_STATUSES.contains(request.getStatus())) {
            throw new IllegalArgumentException(
                    "Status must be ACTIVE, CANCELLED, or FROZEN");
        }

        MemberMembership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new IllegalArgumentException("Membership not found"));

        requireOwnerOrManager(membership.getGym().getGymId(), currentUser);

        if (request.getStatus() == MembershipStatus.ACTIVE
                && membership.getStatus() != MembershipStatus.ACTIVE
                && membershipRepository.existsByMember_MemberIdAndStatus(
                        membership.getMember().getMemberId(), MembershipStatus.ACTIVE)) {
            throw new IllegalArgumentException(
                    "Member already has an ACTIVE membership");
        }

        membership.setStatus(request.getStatus());
        return toResponse(membershipRepository.save(membership));
    }

    private MemberMembership buildMembership(
            Member member,
            MembershipPlan plan,
            LocalDate startDate,
            BigDecimal discountAmount,
            Trainer trainer,
            User createdBy) {

        if (discountAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Discount cannot be negative");
        }
        if (discountAmount.compareTo(plan.getPrice()) > 0) {
            throw new IllegalArgumentException("Discount cannot exceed plan price");
        }

        LocalDate endDate = calculateEndDate(
                startDate, plan.getDurationValue(), plan.getDurationUnit());
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date must be on or after start date");
        }

        BigDecimal totalAmount = plan.getPrice();
        BigDecimal finalAmount = totalAmount.subtract(discountAmount);

        MemberMembership membership = new MemberMembership();
        membership.setGym(member.getGym());
        membership.setBranch(member.getBranch());
        membership.setMember(member);
        membership.setPlan(plan);
        membership.setTrainer(trainer);
        membership.setStartDate(startDate);
        membership.setEndDate(endDate);
        membership.setTotalAmount(totalAmount);
        membership.setDiscountAmount(discountAmount);
        membership.setFinalAmount(finalAmount);
        membership.setStatus(MembershipStatus.ACTIVE);
        membership.setCreatedBy(createdBy);
        return membership;
    }

    private MembershipPlan loadActivePlan(UUID planId, Member member) {
        MembershipPlan plan = planRepository
                .findByPlanIdAndGym_GymId(planId, member.getGym().getGymId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Plan not found in this gym"));

        if (!plan.isActive()) {
            throw new IllegalArgumentException("Plan is not active");
        }

        if (plan.getBranch() != null
                && !plan.getBranch().getBranchId().equals(member.getBranch().getBranchId())) {
            throw new IllegalArgumentException(
                    "Plan is not available for the member's branch");
        }

        return plan;
    }

    private LocalDate calculateEndDate(
            LocalDate start, int durationValue, DurationUnit unit) {
        LocalDate end = switch (unit) {
            case DAYS -> start.plusDays(durationValue);
            case MONTHS -> start.plusMonths(durationValue);
            case YEARS -> start.plusYears(durationValue);
        };
        return end.minusDays(1);
    }

    private Trainer resolveTrainer(UUID trainerId, UUID gymId) {
        if (trainerId == null) {
            return null;
        }
        return trainerRepository.findByTrainerIdAndGym_GymId(trainerId, gymId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Trainer not found in this gym"));
    }

    private void recordInitialPayment(
            MemberMembership membership,
            InitialPaymentRequest initialPayment,
            User currentUser) {

        paymentService.recordPaymentForMembership(
                membership,
                initialPayment.getAmount(),
                initialPayment.getPaymentMethod(),
                initialPayment.getTransactionReference(),
                initialPayment.getRemarks(),
                currentUser);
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
                    "Only OWNER or MANAGER can manage memberships");
        }
    }

    private MembershipResponse toResponse(MemberMembership membership) {
        MembershipResponse response = new MembershipResponse();
        response.setMembershipId(membership.getMembershipId());
        response.setGymId(membership.getGym().getGymId());
        response.setBranchId(membership.getBranch().getBranchId());
        response.setBranchName(membership.getBranch().getBranchName());

        response.setMemberId(membership.getMember().getMemberId());
        if (membership.getMember().getUser() != null) {
            User memberUser = membership.getMember().getUser();
            response.setMemberName(
                    memberUser.getFirstName() + " " + memberUser.getLastName());
        }

        response.setPlanId(membership.getPlan().getPlanId());
        response.setPlanName(membership.getPlan().getPlanName());

        if (membership.getTrainer() != null) {
            response.setTrainerId(membership.getTrainer().getTrainerId());
            if (membership.getTrainer().getUser() != null) {
                User trainerUser = membership.getTrainer().getUser();
                response.setTrainerName(
                        trainerUser.getFirstName() + " " + trainerUser.getLastName());
            }
        }

        response.setStartDate(membership.getStartDate());
        response.setEndDate(membership.getEndDate());
        response.setTotalAmount(membership.getTotalAmount());
        response.setDiscountAmount(membership.getDiscountAmount());
        response.setFinalAmount(membership.getFinalAmount());
        response.setStatus(membership.getStatus());

        PaymentSummary summary = paymentService.getSummary(membership);
        response.setPaidAmount(summary.getPaidAmount());
        response.setDueAmount(summary.getDueAmount());
        response.setPaymentStatus(summary.getPaymentStatus());

        if (membership.getCreatedBy() != null) {
            response.setCreatedBy(membership.getCreatedBy().getUserId());
        }

        return response;
    }
}
