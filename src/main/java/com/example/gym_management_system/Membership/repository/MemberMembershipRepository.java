package com.example.gym_management_system.Membership.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.gym_management_system.Common.enums.MembershipStatus;
import com.example.gym_management_system.Membership.entity.MemberMembership;

public interface MemberMembershipRepository extends JpaRepository<MemberMembership, UUID> {

    List<MemberMembership> findByGym_GymIdOrderByCreatedAtDesc(UUID gymId);

    List<MemberMembership> findByGym_GymIdAndMember_MemberIdOrderByCreatedAtDesc(
            UUID gymId, UUID memberId);

    List<MemberMembership> findByGym_GymIdAndStatusOrderByEndDateAsc(
            UUID gymId, MembershipStatus status);

    boolean existsByMember_MemberIdAndStatus(UUID memberId, MembershipStatus status);

    Optional<MemberMembership> findByMembershipIdAndGym_GymId(UUID membershipId, UUID gymId);

    Optional<MemberMembership> findFirstByMember_MemberIdAndStatusOrderByCreatedAtDesc(
            UUID memberId, MembershipStatus status);
}
