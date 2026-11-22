package com.techpulse.rbac.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.techpulse.rbac.entity.RolePermission;

public interface RolePermissionRepository
        extends JpaRepository<RolePermission, Long> {

    boolean existsByRoleIdAndPermissionId(
            Long roleId, Long permissionId);

    List<RolePermission> findByRoleId(Long roleId);
}
