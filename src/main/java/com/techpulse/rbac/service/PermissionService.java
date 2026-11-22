
package com.techpulse.rbac.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.techpulse.rbac.dto.request.PermissionRequest;
import com.techpulse.rbac.entity.Permission;
import com.techpulse.rbac.exception.DuplicateResourceException;
import com.techpulse.rbac.repository.PermissionRepository;

@Service
public class PermissionService {

    private final PermissionRepository permissionRepository;

    public PermissionService(PermissionRepository permissionRepository) {
        this.permissionRepository = permissionRepository;
    }

    @Transactional
    public Permission createPermission(PermissionRequest request) {

        String permissionName = request.name()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (permissionRepository.existsByName(permissionName)) {
            throw new DuplicateResourceException(
                    "Permission already exists: " + permissionName);
        }

        Permission permission = new Permission(permissionName);

        return permissionRepository.save(permission);
    }

    @Transactional(readOnly = true)
    public List<Permission> getAllPermissions() {
        return permissionRepository.findAll();
    }
}
