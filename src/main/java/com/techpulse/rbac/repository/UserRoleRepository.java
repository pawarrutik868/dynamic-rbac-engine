package com.techpulse.rbac.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.techpulse.rbac.entity.UserRole;

public interface UserRoleRepository
        extends JpaRepository<UserRole, Long> {

    boolean existsByUserIdAndRoleId(Long userId, Long roleId);

    List<UserRole> findByUserId(Long userId);
}
