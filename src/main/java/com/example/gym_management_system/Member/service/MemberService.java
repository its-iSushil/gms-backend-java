package com.example.gym_management_system.Member.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gym_management_system.Branch.entity.Branch;
import com.example.gym_management_system.Branch.repository.BranchRepository;
import com.example.gym_management_system.Common.enums.GymRoles;
import com.example.gym_management_system.Gym.entity.Gym;
import com.example.gym_management_system.Gym.entity.GymUser;
import com.example.gym_management_system.Gym.repository.GymRepository;
import com.example.gym_management_system.Gym.repository.GymUserRepository;
import com.example.gym_management_system.Member.dto.CreateMemberRequest;
import com.example.gym_management_system.Member.dto.MemberResponse;
import com.example.gym_management_system.Member.dto.UpdateMemberRequest;
import com.example.gym_management_system.Member.dto.UpdateMemberStatusRequest;
import com.example.gym_management_system.Member.entity.Member;
import com.example.gym_management_system.Member.repository.MemberRepository;
import com.example.gym_management_system.Trainer.Repository.TrainerRepository;
import com.example.gym_management_system.Trainer.entity.Trainer;
import com.example.gym_management_system.User.Entity.User;
import com.example.gym_management_system.User.Repository.UserRepository;

@Service
public class MemberService {

    private final MemberRepository memberRepository;
    private final GymRepository gymRepository;
    private final GymUserRepository gymUserRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final TrainerRepository trainerRepository;

    public MemberService(
            MemberRepository memberRepository,
            GymRepository gymRepository,
            GymUserRepository gymUserRepository,
            BranchRepository branchRepository,
            UserRepository userRepository,
            TrainerRepository trainerRepository) {
        this.memberRepository = memberRepository;
        this.gymRepository = gymRepository;
        this.gymUserRepository = gymUserRepository;
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
        this.trainerRepository = trainerRepository;
    }

    @Transactional
    public MemberResponse createMember(CreateMemberRequest request, User currentUser) {
        requireOwnerOrManager(request.getGymId(), currentUser);

        Gym gym = gymRepository.findById(request.getGymId())
                .orElseThrow(() -> new IllegalArgumentException("Gym not found"));

        Branch branch = branchRepository
                .findByBranchIdAndGym_GymId(request.getBranchId(), request.getGymId())
                .orElseThrow(() -> new IllegalArgumentException("Branch not found in this gym"));

        User memberAccount = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!memberAccount.isActive()) {
            throw new IllegalArgumentException("User account is inactive");
        }

        if (memberRepository.existsByGym_GymIdAndUser_UserId(
                gym.getGymId(), memberAccount.getUserId())) {
            throw new IllegalArgumentException("User is already a member in this gym");
        }

        GymUser existingGymUser = gymUserRepository
                .findByGym_GymIdAndUser_UserId(gym.getGymId(), memberAccount.getUserId())
                .orElse(null);

        if (existingGymUser == null) {
            GymUser gymUser = new GymUser();
            gymUser.setGym(gym);
            gymUser.setUser(memberAccount);
            gymUser.setRole(GymRoles.MEMBER);
            gymUser.setStatus("ACTIVE");
            gymUserRepository.save(gymUser);
        } else if (existingGymUser.getRole() == GymRoles.OWNER) {
            throw new IllegalArgumentException("Owner cannot be onboarded as member");
        } else if (existingGymUser.getRole() != GymRoles.MEMBER) {
            throw new IllegalArgumentException(
                    "User already has role " + existingGymUser.getRole() + " in this gym");
        }

        Trainer assignedTrainer = resolveTrainer(
                request.getAssignedTrainerId(), gym.getGymId());

        Member member = new Member();
        member.setGym(gym);
        member.setBranch(branch);
        member.setUser(memberAccount);
        // Satisfy V7 NOT NULL identity columns from linked User (not API inputs)
        member.setFirstName(memberAccount.getFirstName());
        member.setLastName(memberAccount.getLastName());
        member.setEmail(memberAccount.getEmail());
        member.setPhoneNumber(
                memberAccount.getPhoneNumber() != null && !memberAccount.getPhoneNumber().isBlank()
                        ? memberAccount.getPhoneNumber()
                        : "N/A");
        member.setGender(request.getGender());
        member.setDateOfBirth(request.getDateOfBirth());
        member.setCity(request.getCity());
        member.setAddress(request.getAddress());
        member.setEmergencyContactName(request.getEmergencyContactName());
        member.setEmergencyContactNumber(request.getEmergencyContactNumber());
        member.setAssignedTrainer(assignedTrainer);
        member.setJoiningDate(
                request.getJoiningDate() != null ? request.getJoiningDate() : LocalDate.now());
        member.setStatus("ACTIVE");

        return toResponse(memberRepository.save(member));
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> listMembers(UUID gymId, UUID branchId, User currentUser) {
        requireOwnerOrManager(gymId, currentUser);

        List<Member> members = (branchId == null)
                ? memberRepository.findByGym_GymIdOrderByCreatedAtDesc(gymId)
                : memberRepository.findByGym_GymIdAndBranch_BranchIdOrderByCreatedAtDesc(
                        gymId, branchId);

        return members.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public MemberResponse getMember(UUID memberId, User currentUser) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));
        requireOwnerOrManager(member.getGym().getGymId(), currentUser);
        return toResponse(member);
    }

    @Transactional
    public MemberResponse updateMember(
            UUID memberId, UpdateMemberRequest request, User currentUser) {

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));

        requireOwnerOrManager(member.getGym().getGymId(), currentUser);

        if (request.getBranchId() != null
                && !request.getBranchId().equals(member.getBranch().getBranchId())) {
            Branch branch = branchRepository
                    .findByBranchIdAndGym_GymId(
                            request.getBranchId(), member.getGym().getGymId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Branch not found in this gym"));
            member.setBranch(branch);
        }

        if (Boolean.TRUE.equals(request.getClearAssignedTrainer())) {
            member.setAssignedTrainer(null);
        } else if (request.getAssignedTrainerId() != null) {
            member.setAssignedTrainer(
                    resolveTrainer(request.getAssignedTrainerId(), member.getGym().getGymId()));
        }

        if (request.getGender() != null) {
            member.setGender(request.getGender());
        }
        if (request.getDateOfBirth() != null) {
            member.setDateOfBirth(request.getDateOfBirth());
        }
        if (request.getCity() != null) {
            member.setCity(request.getCity());
        }
        if (request.getAddress() != null) {
            member.setAddress(request.getAddress());
        }
        if (request.getEmergencyContactName() != null) {
            member.setEmergencyContactName(request.getEmergencyContactName());
        }
        if (request.getEmergencyContactNumber() != null) {
            member.setEmergencyContactNumber(request.getEmergencyContactNumber());
        }
        if (request.getJoiningDate() != null) {
            member.setJoiningDate(request.getJoiningDate());
        }

        return toResponse(memberRepository.save(member));
    }

    @Transactional
    public MemberResponse updateStatus(
            UUID memberId, UpdateMemberStatusRequest request, User currentUser) {

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));

        requireOwnerOrManager(member.getGym().getGymId(), currentUser);
        member.setStatus(request.getStatus());

        if (member.getUser() != null) {
            gymUserRepository
                    .findByGym_GymIdAndUser_UserId(
                            member.getGym().getGymId(), member.getUser().getUserId())
                    .ifPresent(gu -> {
                        if (gu.getRole() == GymRoles.MEMBER) {
                            gu.setStatus(request.getStatus());
                        }
                    });
        }

        return toResponse(memberRepository.save(member));
    }

    private Trainer resolveTrainer(UUID trainerId, UUID gymId) {
        if (trainerId == null) {
            return null;
        }
        return trainerRepository.findByTrainerIdAndGym_GymId(trainerId, gymId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Trainer not found in this gym"));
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
                    "Only OWNER or MANAGER can manage members");
        }
    }

    private MemberResponse toResponse(Member member) {
        MemberResponse response = new MemberResponse();
        response.setMemberId(member.getMemberId());
        response.setGymId(member.getGym().getGymId());
        response.setBranchId(member.getBranch().getBranchId());
        response.setBranchName(member.getBranch().getBranchName());

        if (member.getUser() != null) {
            response.setUserId(member.getUser().getUserId());
            response.setFirstName(member.getUser().getFirstName());
            response.setLastName(member.getUser().getLastName());
            response.setEmail(member.getUser().getEmail());
            response.setPhoneNumber(member.getUser().getPhoneNumber());
        }

        response.setGender(member.getGender());
        response.setDateOfBirth(member.getDateOfBirth());
        response.setCity(member.getCity());
        response.setAddress(member.getAddress());
        response.setEmergencyContactName(member.getEmergencyContactName());
        response.setEmergencyContactNumber(member.getEmergencyContactNumber());

        if (member.getAssignedTrainer() != null) {
            response.setAssignedTrainerId(member.getAssignedTrainer().getTrainerId());
            if (member.getAssignedTrainer().getUser() != null) {
                User trainerUser = member.getAssignedTrainer().getUser();
                response.setAssignedTrainerName(
                        trainerUser.getFirstName() + " " + trainerUser.getLastName());
            }
        }

        response.setJoiningDate(member.getJoiningDate());
        response.setStatus(member.getStatus());
        return response;
    }
}
