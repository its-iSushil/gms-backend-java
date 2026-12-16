package com.example.gym_management_system.Branch.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.gym_management_system.Branch.entity.BranchUser;
import com.example.gym_management_system.Common.enums.GymRoles;

public interface BranchUserRepository extends JpaRepository<BranchUser, UUID> {
    
    Optional<BranchUser> findByBranch_BranchIdAndUser_UserIdAndRoleAndActiveTrue(
        UUID branchId, UUID userId, GymRoles role);

    boolean existsByBranch_BranchIdAndUser_UserIdAndRoleAndActiveTrue(
        UUID branchId, UUID userId, GymRoles role);
}
