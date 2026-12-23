package com.example.gym_management_system.User.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gym_management_system.Common.enums.PlatformRole;
import com.example.gym_management_system.User.Entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByPlatformRoleIsNotNull();

    List<User> findByPlatformRole(PlatformRole platformRole);

    List<User> findByGymId(UUID gymId);
}
