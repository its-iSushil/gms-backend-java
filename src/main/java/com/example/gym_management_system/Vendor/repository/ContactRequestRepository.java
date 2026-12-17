package com.example.gym_management_system.Vendor.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.gym_management_system.Common.enums.ContactRequestStatus;
import com.example.gym_management_system.Vendor.entity.ContactRequest;

public interface ContactRequestRepository extends JpaRepository<ContactRequest, UUID> {

    long countByStatus(ContactRequestStatus status);

    List<ContactRequest> findTop10ByOrderByCreatedAtDesc();

    @Query("""
            SELECT c FROM ContactRequest c
            WHERE (:status IS NULL OR c.status = :status)
              AND (
                   :search IS NULL OR :search = ''
                   OR LOWER(c.ownerFirstName) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(c.ownerLastName) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(c.ownerEmail) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(c.gymName) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(c.gymCity, '')) LIKE LOWER(CONCAT('%', :search, '%'))
              )
            ORDER BY c.createdAt DESC
            """)
    List<ContactRequest> search(
            @Param("status") ContactRequestStatus status,
            @Param("search") String search);
}
