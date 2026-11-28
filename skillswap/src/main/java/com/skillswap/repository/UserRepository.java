package com.skillswap.repository;

import com.skillswap.entity.User;
import com.skillswap.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    List<User> findByActiveTrueAndRoleAndIdNot(Role role, Long id);

    long countByRole(Role role);

    long countByActiveTrue();

    @Query("SELECT u FROM User u WHERE " +
           "LOWER(u.fullName) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(u.collegeOrOrganization) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(u.location) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "ORDER BY u.createdAt DESC")
    List<User> searchUsers(@Param("q") String query);

    List<User> findAllByOrderByCreatedAtDesc();
}
