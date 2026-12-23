package com.example.gym_management_system.Branch.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.gym_management_system.Branch.entity.Branch;


public interface BranchRepository extends JpaRepository<Branch, UUID> {
    boolean existsByGym_GymIdAndBranchCodeIgnoreCase(UUID gymId, String branchCode);

    List<Branch> findByGym_GymIdOrderByBranchNameAsc(UUID gymId);
    
    Optional<Branch> findByBranchIdAndGym_GymId(UUID branchId, UUID gymId);

   
}
