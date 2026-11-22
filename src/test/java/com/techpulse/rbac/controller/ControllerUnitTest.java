
package com.techpulse.rbac.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.techpulse.rbac.dto.request.PermissionRequest;
import com.techpulse.rbac.dto.request.RoleRequest;
import com.techpulse.rbac.entity.Permission;
import com.techpulse.rbac.entity.Role;
import com.techpulse.rbac.service.PermissionService;
import com.techpulse.rbac.service.RolePermissionService;
import com.techpulse.rbac.service.RoleService;
import com.techpulse.rbac.service.UserRoleService;

@ExtendWith(MockitoExtension.class)
class ControllerUnitTest {

    @Mock
    private RoleService roleService;

    @Mock
    private PermissionService permissionService;

    @Mock
    private RolePermissionService rolePermissionService;

    @Mock
    private UserRoleService userRoleService;

    private RoleController roleController;
    private PermissionController permissionController;
    private RoleAssignmentController roleAssignmentController;
    private SecureDataController secureDataController;

    @BeforeEach
    void setUp() {
        roleController = new RoleController(roleService);
        permissionController = new PermissionController(permissionService);
        roleAssignmentController =
                new RoleAssignmentController(rolePermissionService, userRoleService);
        secureDataController = new SecureDataController();
    }

    @Test
    void createRoleSuccessfully() {

        RoleRequest request = new RoleRequest("MANAGER");

        Role role = mock(Role.class);
        when(role.getId()).thenReturn(1L);
        when(role.getName()).thenReturn("MANAGER");

        when(roleService.createRole(request)).thenReturn(role);

        ResponseEntity<Map<String, Object>> response =
                roleController.createRole(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("Role created successfully",
                response.getBody().get("message"));
        assertEquals(1L, response.getBody().get("roleId"));
        assertEquals("MANAGER", response.getBody().get("roleName"));

        verify(roleService).createRole(request);
    }

    @Test
    void createPermissionSuccessfully() {

        PermissionRequest request = new PermissionRequest("EMPLOYEE_READ");

        Permission permission = mock(Permission.class);
        when(permission.getId()).thenReturn(1L);
        when(permission.getName()).thenReturn("EMPLOYEE_READ");

        when(permissionService.createPermission(request)).thenReturn(permission);

        ResponseEntity<Map<String, Object>> response =
                permissionController.createPermission(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("Permission created successfully",
                response.getBody().get("message"));
        assertEquals(1L, response.getBody().get("permissionId"));
        assertEquals("EMPLOYEE_READ",
                response.getBody().get("permissionName"));

        verify(permissionService).createPermission(request);
    }

    @Test
    void assignPermissionSuccessfully() {

        ResponseEntity<Map<String, String>> response =
                roleAssignmentController.assignPermission(1L, 2L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Permission assigned to role successfully",
                response.getBody().get("message"));

        verify(rolePermissionService).assignPermission(1L, 2L);
    }

    @Test
    void assignRoleSuccessfully() {

        ResponseEntity<Map<String, String>> response =
                roleAssignmentController.assignRole(1L, 2L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Role assigned to user successfully",
                response.getBody().get("message"));

        verify(userRoleService).assignRole(1L, 2L);
    }

    @Test
    void getSecureDataSuccessfully() {

        Map<String, String> response =
                secureDataController.getSecureData();

        assertNotNull(response);
        assertEquals("SUCCESS", response.get("status"));
        assertEquals("Access granted to secure data",
                response.get("message"));
    }
}
