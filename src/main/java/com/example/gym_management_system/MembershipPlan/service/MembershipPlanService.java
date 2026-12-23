package com.example.gym_management_system.MembershipPlan.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.gym_management_system.Common.enums.GymRoles;
import com.example.gym_management_system.Common.service.AuthorizationService;
import com.example.gym_management_system.Branch.entity.Branch;
import com.example.gym_management_system.Branch.repository.BranchRepository;
import com.example.gym_management_system.Gym.entity.Gym;
import com.example.gym_management_system.Gym.entity.GymUser;
import com.example.gym_management_system.Gym.repository.GymRepository;
import com.example.gym_management_system.Gym.repository.GymUserRepository;
import com.example.gym_management_system.MembershipPlan.dto.CreateMembershipPlanRequest;
import com.example.gym_management_system.MembershipPlan.dto.MembershipPlanResponse;
import com.example.gym_management_system.MembershipPlan.dto.UpdateMembershipPlanRequest;
import com.example.gym_management_system.MembershipPlan.dto.UpdateMembershipPlanStatusRequest;
import com.example.gym_management_system.MembershipPlan.entity.MembershipPlan;
import com.example.gym_management_system.MembershipPlan.repository.MembershipPlanRepository;
import com.example.gym_management_system.User.Entity.User;

import org.springframework.transaction.annotation.Transactional;

@Service
public class MembershipPlanService {
    
    private final MembershipPlanRepository planRepository;
    private final GymRepository gymRepository;
    private final GymUserRepository gymUserRepository;
    private final BranchRepository branchRepository;
    private final AuthorizationService authorizationService;

    public MembershipPlanService(
        MembershipPlanRepository planRepository,
        GymRepository gymRepository,
        GymUserRepository gymUserRepository,
        BranchRepository branchRepository,
        AuthorizationService authorizationService
    ) {
        this.planRepository = planRepository;
        this.gymRepository = gymRepository;
        this.gymUserRepository = gymUserRepository;
        this.branchRepository = branchRepository;
        this.authorizationService = authorizationService;
    }

    @Transactional
    public MembershipPlanResponse create(CreateMembershipPlanRequest request, User currentUser) {
        requireOwnerOrManager(request.getGymId(), currentUser);
        Gym gym = gymRepository.findById(request.getGymId())
                .orElseThrow(() -> new IllegalArgumentException("Gym not found"));
        if (planRepository.existsByGym_GymIdAndPlanNameIgnoreCase(
                gym.getGymId(), request.getPlanName().trim())) {
            throw new IllegalArgumentException("Plan name already exists in this gym");
        }
        MembershipPlan plan = new MembershipPlan();
        plan.setGym(gym);
        plan.setPlanName(request.getPlanName().trim());
        plan.setDurationValue(request.getDurationValue());
        plan.setDurationUnit(request.getDurationUnit());
        plan.setPrice(request.getPrice());
        plan.setDescription(request.getDescription());
        plan.setActive(true);
        if (request.getBranchId() != null) {
            Branch branch = branchRepository
                    .findByBranchIdAndGym_GymId(request.getBranchId(), gym.getGymId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Branch not found in this gym"));
            plan.setBranch(branch);
        }
        return toResponse(planRepository.save(plan));
    }

    @Transactional(readOnly = true)
    public List<MembershipPlanResponse> list(
            UUID gymId, UUID branchId, Boolean activeOnly, User currentUser) {
        requireOwnerOrManager(gymId, currentUser);
        List<MembershipPlan> plans;
        if (branchId != null) {
            plans = planRepository
                    .findByGym_GymIdAndBranch_BranchIdOrderByPlanNameAsc(gymId, branchId);
            // also include gym-wide plans for that branch UX
            plans = new java.util.ArrayList<>(plans);
            plans.addAll(planRepository.findByGym_GymIdAndBranchIsNullOrderByPlanNameAsc(gymId));
        } else if (Boolean.TRUE.equals(activeOnly)) {
            plans = planRepository.findByGym_GymIdAndActiveTrueOrderByPlanNameAsc(gymId);
        } else {
            plans = planRepository.findByGym_GymIdOrderByPlanNameAsc(gymId);
        }
        return plans.stream()
                .filter(p -> activeOnly == null || !activeOnly || p.isActive())
                .distinct()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MembershipPlanResponse get(UUID planId, User currentUser) {
        MembershipPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));
        requireOwnerOrManager(plan.getGym().getGymId(), currentUser);
        return toResponse(plan);
    }

    @Transactional
    public MembershipPlanResponse update(
            UUID planId, UpdateMembershipPlanRequest request, User currentUser) {
        MembershipPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));
        requireOwnerOrManager(plan.getGym().getGymId(), currentUser);
        if (request.getPlanName() != null) {
            String name = request.getPlanName().trim();
            if (planRepository.existsByGym_GymIdAndPlanNameIgnoreCaseAndPlanIdNot(
                    plan.getGym().getGymId(), name, plan.getPlanId())) {
                throw new IllegalArgumentException("Plan name already exists in this gym");
            }
            plan.setPlanName(name);
        }
        if (Boolean.TRUE.equals(request.getClearBranch())) {
            plan.setBranch(null);
        } else if (request.getBranchId() != null) {
            Branch branch = branchRepository
                    .findByBranchIdAndGym_GymId(
                            request.getBranchId(), plan.getGym().getGymId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Branch not found in this gym"));
            plan.setBranch(branch);
        }
        if (request.getDurationValue() != null) {
            plan.setDurationValue(request.getDurationValue());
        }
        if (request.getDurationUnit() != null) {
            plan.setDurationUnit(request.getDurationUnit());
        }
        if (request.getPrice() != null) {
            plan.setPrice(request.getPrice());
        }
        if (request.getDescription() != null) {
            plan.setDescription(request.getDescription());
        }
        return toResponse(planRepository.save(plan));
    }

    @Transactional
    public MembershipPlanResponse updateStatus(
            UUID planId, UpdateMembershipPlanStatusRequest request, User currentUser) {
        MembershipPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));
        requireOwnerOrManager(plan.getGym().getGymId(), currentUser);
        plan.setActive(request.getActive());
        return toResponse(planRepository.save(plan));
    }

    private void requireOwnerOrManager(UUID gymId, User currentUser) {
        authorizationService.requireActiveUser(currentUser);
        GymUser gymUser = gymUserRepository
                .findByGym_GymIdAndUser_UserIdAndStatus(
                        gymId, currentUser.getUserId(), "ACTIVE")
                .orElseThrow(() -> new IllegalArgumentException(
                        "You do not belong to this gym"));
        if (gymUser.getRole() != GymRoles.OWNER
                && gymUser.getRole() != GymRoles.MANAGER) {
            throw new IllegalArgumentException(
                    "Only OWNER or MANAGER can manage membership plans");
        }
        // If user.gymId is set, it must match
        if (currentUser.getGymId() != null
                && !currentUser.getGymId().equals(gymId)) {
            throw new IllegalArgumentException("Gym mismatch for current user");
        }
    }

    private MembershipPlanResponse toResponse(MembershipPlan plan) {
        MembershipPlanResponse response = new MembershipPlanResponse();
        response.setPlanId(plan.getPlanId());
        response.setGymId(plan.getGym().getGymId());
        if (plan.getBranch() != null) {
            response.setBranchId(plan.getBranch().getBranchId());
            response.setBranchName(plan.getBranch().getBranchName());
        }
        response.setPlanName(plan.getPlanName());
        response.setDurationValue(plan.getDurationValue());
        response.setDurationUnit(plan.getDurationUnit());
        response.setPrice(plan.getPrice());
        response.setDescription(plan.getDescription());
        response.setActive(plan.isActive());
        return response;
    }

    
}
