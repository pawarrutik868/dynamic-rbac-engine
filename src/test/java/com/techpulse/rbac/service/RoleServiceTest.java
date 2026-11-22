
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

import com.techpulse.rbac.dto.request.RoleRequest;
import com.techpulse.rbac.entity.Role;
import com.techpulse.rbac.exception.DuplicateResourceException;
import com.techpulse.rbac.repository.RoleRepository;

@ExtendWith(MockitoExtension.class)
class RoleServiceTest {

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private RoleService roleService;

    @Test
    void createRoleSuccessfully() {

        RoleRequest request = new RoleRequest(" manager ");

        when(roleRepository.existsByName("MANAGER"))
                .thenReturn(false);

        Role savedRole = new Role("MANAGER");

        when(roleRepository.save(any(Role.class)))
                .thenReturn(savedRole);

        Role result = roleService.createRole(request);

        assertNotNull(result);
        assertSame(savedRole, result);

        verify(roleRepository).existsByName("MANAGER");
        verify(roleRepository).save(any(Role.class));
    }

    @Test
    void createRoleShouldThrowExceptionWhenRoleAlreadyExists() {

        RoleRequest request = new RoleRequest("MANAGER");

        when(roleRepository.existsByName("MANAGER"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> roleService.createRole(request)
        );

        verify(roleRepository).existsByName("MANAGER");
        verify(roleRepository, never()).save(any(Role.class));
    }

    @Test
    void getAllRolesSuccessfully() {

        List<Role> roles = List.of(
                new Role("ADMIN"),
                new Role("USER")
        );

        when(roleRepository.findAll()).thenReturn(roles);

        List<Role> result = roleService.getAllRoles();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertSame(roles, result);

        verify(roleRepository).findAll();
    }
}
