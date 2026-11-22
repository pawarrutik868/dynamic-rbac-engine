
package com.techpulse.rbac.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.techpulse.rbac.dto.request.PermissionRequest;
import com.techpulse.rbac.entity.Permission;
import com.techpulse.rbac.service.PermissionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/permissions")
public class PermissionController {

    private final PermissionService permissionService;

    public PermissionController(PermissionService permissionService) {
        this.permissionService = permissionService;
    }
    
    @PreAuthorize("hasPermission(null, 'PERMISSION_CREATE')")
    @PostMapping
    public ResponseEntity<Map<String, Object>> createPermission(
            @Valid @RequestBody PermissionRequest request) {

        Permission permission =
                permissionService.createPermission(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                    "message", "Permission created successfully",
                    "permissionId", permission.getId(),
                    "permissionName", permission.getName()
                ));
    }
}
