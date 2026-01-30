package com.webtrak.admin_service.repository;

import com.webtrak.admin_service.entity.User;
import com.webtrak.admin_service.enum_.UserStatus;
import com.webtrak.admin_service.enum_.UserType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for User entity
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByEmployeeId(String employeeId);

    boolean existsByEmail(String email);

    boolean existsByEmployeeId(String employeeId);

    /**
     * Search users with filters
     * HR can filter by search term, user type, status
     */
    @Query("SELECT u FROM User u WHERE " +
           "(:searchTerm IS NULL OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.employeeId) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) AND " +
           "(:userType IS NULL OR u.userType = :userType) AND " +
           "(:status IS NULL OR u.status = :status)")
    Page<User> searchUsers(
        @Param("searchTerm") String searchTerm,
        @Param("userType") UserType userType,
        @Param("status") UserStatus status,
        Pageable pageable
    );
}

