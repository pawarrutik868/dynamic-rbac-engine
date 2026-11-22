
package com.techpulse.rbac.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.techpulse.rbac.service.RolePermissionService;
import com.techpulse.rbac.service.UserRoleService;

@RestController
public class RoleAssignmentController {

    private final RolePermissionService rolePermissionService;
    private final UserRoleService userRoleService;

    public RoleAssignmentController(
            RolePermissionService rolePermissionService,
            UserRoleService userRoleService) {

        this.rolePermissionService = rolePermissionService;
        this.userRoleService = userRoleService;
    }
    
    @PreAuthorize("hasPermission(null, 'ROLE_ASSIGN')")
    @PostMapping("/roles/{roleId}/permissions/{permissionId}")
    public ResponseEntity<Map<String, String>> assignPermission(
            @PathVariable Long roleId,
            @PathVariable Long permissionId) {

        rolePermissionService.assignPermission(roleId, permissionId);

        return ResponseEntity.ok(Map.of(
            "message", "Permission assigned to role successfully"
        ));
    }
    
    @PreAuthorize("hasPermission(null, 'ROLE_ASSIGN')")
    @PostMapping("/users/{userId}/roles/{roleId}")
    public ResponseEntity<Map<String, String>> assignRole(
            @PathVariable Long userId,
            @PathVariable Long roleId) {

        userRoleService.assignRole(userId, roleId);

        return ResponseEntity.ok(Map.of(
            "message", "Role assigned to user successfully"
        ));
    }
}
