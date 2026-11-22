
package com.techpulse.rbac.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.techpulse.rbac.dto.request.PermissionRequest;
import com.techpulse.rbac.entity.Permission;
import com.techpulse.rbac.exception.DuplicateResourceException;
import com.techpulse.rbac.repository.PermissionRepository;

@ExtendWith(MockitoExtension.class)
class PermissionServiceTest {

    @Mock
    private PermissionRepository permissionRepository;

    @InjectMocks
    private PermissionService permissionService;

    @Test
    void createPermissionSuccessfully() {

        PermissionRequest request = new PermissionRequest(" employee_read ");

        when(permissionRepository.existsByName("EMPLOYEE_READ"))
                .thenReturn(false);

        Permission savedPermission = new Permission("EMPLOYEE_READ");

        when(permissionRepository.save(any(Permission.class)))
                .thenReturn(savedPermission);

        Permission result = permissionService.createPermission(request);

        assertNotNull(result);
        assertSame(savedPermission, result);

        verify(permissionRepository).existsByName("EMPLOYEE_READ");
        verify(permissionRepository).save(any(Permission.class));
    }

    @Test
    void createPermissionShouldThrowExceptionWhenAlreadyExists() {

        PermissionRequest request = new PermissionRequest("EMPLOYEE_READ");

        when(permissionRepository.existsByName("EMPLOYEE_READ"))
                .thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> permissionService.createPermission(request));

        verify(permissionRepository).existsByName("EMPLOYEE_READ");
        verify(permissionRepository, never()).save(any(Permission.class));
    }

    @Test
    void getAllPermissionsSuccessfully() {

        List<Permission> permissions = List.of(
                new Permission("ROLE_CREATE"),
                new Permission("EMPLOYEE_READ")
        );

        when(permissionRepository.findAll()).thenReturn(permissions);

        List<Permission> result = permissionService.getAllPermissions();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertSame(permissions, result);

        verify(permissionRepository).findAll();
    }
}
