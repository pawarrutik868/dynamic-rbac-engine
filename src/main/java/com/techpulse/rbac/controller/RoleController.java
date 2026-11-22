
package com.techpulse.rbac.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.techpulse.rbac.dto.request.RoleRequest;
import com.techpulse.rbac.entity.Role;
import com.techpulse.rbac.service.RoleService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/roles")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }
    
    @PreAuthorize("hasPermission(null, 'ROLE_CREATE')")
    @PostMapping
    public ResponseEntity<Map<String, Object>> createRole(
            @Valid @RequestBody RoleRequest request) {

        Role role = roleService.createRole(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                    "message", "Role created successfully",
                    "roleId", role.getId(),
                    "roleName", role.getName()
                ));
    }
}
