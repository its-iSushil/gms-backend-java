package com.example.gym_management_system.Member.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.gym_management_system.Member.entity.Member;

public interface MemberRepository extends JpaRepository<Member, UUID> {

    boolean existsByGym_GymIdAndUser_UserId(UUID gymId, UUID userId);

    List<Member> findByGym_GymIdOrderByCreatedAtDesc(UUID gymId);

    List<Member> findByGym_GymIdAndBranch_BranchIdOrderByCreatedAtDesc(UUID gymId, UUID branchId);

    Optional<Member> findByMemberIdAndGym_GymId(UUID memberId, UUID gymId);
}
