
package com.techpulse.rbac.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.techpulse.rbac.entity.Permission;
import com.techpulse.rbac.entity.Role;
import com.techpulse.rbac.entity.RolePermission;
import com.techpulse.rbac.exception.DuplicateResourceException;
import com.techpulse.rbac.exception.ResourceNotFoundException;
import com.techpulse.rbac.repository.PermissionRepository;
import com.techpulse.rbac.repository.RolePermissionRepository;
import com.techpulse.rbac.repository.RoleRepository;

@ExtendWith(MockitoExtension.class)
class RolePermissionServiceTest {

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PermissionRepository permissionRepository;

    @Mock
    private RolePermissionRepository rolePermissionRepository;

    @InjectMocks
    private RolePermissionService rolePermissionService;

    @Test
    void assignPermissionSuccessfully() {

        Role role = org.mockito.Mockito.mock(Role.class);
        Permission permission = org.mockito.Mockito.mock(Permission.class);

        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(permissionRepository.findById(2L)).thenReturn(Optional.of(permission));
        when(rolePermissionRepository.existsByRoleIdAndPermissionId(1L, 2L))
                .thenReturn(false);

        rolePermissionService.assignPermission(1L, 2L);

        verify(rolePermissionRepository).save(any(RolePermission.class));
    }

    @Test
    void assignPermissionShouldThrowExceptionWhenRoleNotFound() {

        when(roleRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> rolePermissionService.assignPermission(1L, 2L));

        verify(rolePermissionRepository, never()).save(any(RolePermission.class));
    }

    @Test
    void assignPermissionShouldThrowExceptionWhenPermissionNotFound() {

        Role role = org.mockito.Mockito.mock(Role.class);

        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(permissionRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> rolePermissionService.assignPermission(1L, 2L));

        verify(rolePermissionRepository, never()).save(any(RolePermission.class));
    }

    @Test
    void assignPermissionShouldThrowExceptionWhenAlreadyAssigned() {

        Role role = org.mockito.Mockito.mock(Role.class);
        Permission permission = org.mockito.Mockito.mock(Permission.class);

        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(permissionRepository.findById(2L)).thenReturn(Optional.of(permission));
        when(rolePermissionRepository.existsByRoleIdAndPermissionId(1L, 2L))
                .thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> rolePermissionService.assignPermission(1L, 2L));

        verify(rolePermissionRepository, never()).save(any(RolePermission.class));
    }
}
