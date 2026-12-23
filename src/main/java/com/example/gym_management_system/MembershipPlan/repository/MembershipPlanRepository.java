package com.example.gym_management_system.MembershipPlan.repository;


import com.example.gym_management_system.MembershipPlan.entity.MembershipPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MembershipPlanRepository extends JpaRepository<MembershipPlan, UUID> {

    List<MembershipPlan> findByGym_GymIdOrderByPlanNameAsc(UUID gymId);

    List<MembershipPlan> findByGym_GymIdAndActiveTrueOrderByPlanNameAsc(UUID gymId);

    List<MembershipPlan> findByGym_GymIdAndBranch_BranchIdOrderByPlanNameAsc(
            UUID gymId, UUID branchId);

    List<MembershipPlan> findByGym_GymIdAndBranchIsNullOrderByPlanNameAsc(UUID gymId);

    Optional<MembershipPlan> findByPlanIdAndGym_GymId(UUID planId, UUID gymId);

    boolean existsByGym_GymIdAndPlanNameIgnoreCase(UUID gymId, String planName);
    
    boolean existsByGym_GymIdAndPlanNameIgnoreCaseAndPlanIdNot(
            UUID gymId, String planName, UUID planId);
}