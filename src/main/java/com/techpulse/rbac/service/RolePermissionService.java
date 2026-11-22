
package com.techpulse.rbac.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.techpulse.rbac.entity.Permission;
import com.techpulse.rbac.entity.Role;
import com.techpulse.rbac.entity.RolePermission;
import com.techpulse.rbac.exception.DuplicateResourceException;
import com.techpulse.rbac.exception.ResourceNotFoundException;
import com.techpulse.rbac.repository.PermissionRepository;
import com.techpulse.rbac.repository.RolePermissionRepository;
import com.techpulse.rbac.repository.RoleRepository;

@Service
public class RolePermissionService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;

    public RolePermissionService(
            RoleRepository roleRepository,
            PermissionRepository permissionRepository,
            RolePermissionRepository rolePermissionRepository) {

        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.rolePermissionRepository = rolePermissionRepository;
    }

    @Transactional
    public void assignPermission(Long roleId, Long permissionId) {

        // Find role
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Role not found with ID: " + roleId));

        // Find permission
        Permission permission = permissionRepository
                .findById(permissionId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Permission not found with ID: " + permissionId));

        // Check duplicate assignment
        if (rolePermissionRepository
                .existsByRoleIdAndPermissionId(roleId, permissionId)) {

            throw new DuplicateResourceException(
                    "Permission is already assigned to this role");
        }

        // Create mapping
        RolePermission mapping =
                new RolePermission(role, permission);

        rolePermissionRepository.save(mapping);
    }
}
