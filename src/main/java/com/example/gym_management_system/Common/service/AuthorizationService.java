package com.example.gym_management_system.Common.service;

import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.gym_management_system.Common.enums.GymRoles;
import com.example.gym_management_system.Common.enums.PlatformRole;
import com.example.gym_management_system.Common.enums.UserStatus;
import com.example.gym_management_system.Gym.entity.GymUser;
import com.example.gym_management_system.Gym.repository.GymUserRepository;
import com.example.gym_management_system.User.Entity.User;

@Service
public class AuthorizationService {

    private static final Set<GymRoles> OWNER_CAN_CREATE = EnumSet.of(
            GymRoles.OWNER, GymRoles.MANAGER, GymRoles.TRAINER, GymRoles.STAFF, GymRoles.MEMBER);
    private static final Set<GymRoles> MANAGER_CAN_CREATE = EnumSet.of(
            GymRoles.MANAGER, GymRoles.TRAINER, GymRoles.STAFF, GymRoles.MEMBER);
    private static final Set<GymRoles> TRAINER_CAN_CREATE = EnumSet.of(
            GymRoles.TRAINER, GymRoles.STAFF, GymRoles.MEMBER);

    private final GymUserRepository gymUserRepository;

    public AuthorizationService(GymUserRepository gymUserRepository) {
        this.gymUserRepository = gymUserRepository;
    }

    public void requireVendor(User user) {
        requireActiveUser(user);
        if (user == null || !user.isVendor()) {
            throw new IllegalArgumentException("Vendor access required");
        }
    }

    public void requireVendorAdmin(User user) {
        requireVendor(user);
        if (user.getPlatformRole() != PlatformRole.VENDOR_ADMIN) {
            throw new IllegalArgumentException("Vendor admin access required");
        }
    }

    public void requireActiveUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("Unauthorized");
        }
        if (!user.isActive() || user.getStatus() != UserStatus.ACTIVE) {
            throw new IllegalArgumentException("Account is not active");
        }
    }

    public GymRoles requireGymMembership(User user) {
        requireActiveUser(user);
        if (user.isVendor()) {
            throw new IllegalArgumentException("Gym membership required");
        }
        UUID gymId = user.getGymId();
        if (gymId == null) {
            throw new IllegalArgumentException("User is not assigned to a gym");
        }
        GymUser gymUser = gymUserRepository
                .findByGym_GymIdAndUser_UserIdAndStatus(gymId, user.getUserId(), "ACTIVE")
                .orElseThrow(() -> new IllegalArgumentException("Active gym membership required"));
        return gymUser.getRole();
    }

    public GymRoles requireGymRole(User user, GymRoles... allowed) {
        GymRoles role = requireGymMembership(user);
        for (GymRoles allowedRole : allowed) {
            if (role == allowedRole) {
                return role;
            }
        }
        throw new IllegalArgumentException("Insufficient gym role permissions");
    }

    public void assertCanOnboard(GymRoles callerRole, GymRoles targetRole) {
        if (callerRole == null || targetRole == null) {
            throw new IllegalArgumentException("Role is required");
        }
        Set<GymRoles> allowed = switch (callerRole) {
            case OWNER -> OWNER_CAN_CREATE;
            case MANAGER -> MANAGER_CAN_CREATE;
            case TRAINER -> TRAINER_CAN_CREATE;
            case STAFF, MEMBER -> EnumSet.noneOf(GymRoles.class);
        };
        if (!allowed.contains(targetRole)) {
            throw new IllegalArgumentException(
                    "Role " + callerRole + " cannot create users with role " + targetRole);
        }
    }
}
