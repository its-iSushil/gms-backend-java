package com.example.gym_management_system.Staff.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.gym_management_system.Common.enums.StaffOperation;
import com.example.gym_management_system.Common.enums.StaffStatus;
import com.example.gym_management_system.Staff.entity.Staff;

public interface StaffRepository extends JpaRepository<Staff, UUID> {

    boolean existsByGym_GymIdAndPhoneNumber(UUID gymId, String phoneNumber);

    boolean existsByGym_GymIdAndPhoneNumberAndStaffIdNot(
            UUID gymId, String phoneNumber, UUID staffId);

    @Query("""
            select s from Staff s
            where s.gym.gymId = :gymId
              and (:branchId is null or s.branch.branchId = :branchId)
              and (:operation is null or s.operation = :operation)
              and (:status is null or s.status = :status)
            order by s.createdAt desc
            """)
    List<Staff> findFiltered(
            @Param("gymId") UUID gymId,
            @Param("branchId") UUID branchId,
            @Param("operation") StaffOperation operation,
            @Param("status") StaffStatus status);
}
