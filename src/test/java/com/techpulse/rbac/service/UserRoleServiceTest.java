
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
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import com.techpulse.rbac.entity.Role;
import com.techpulse.rbac.entity.User;
import com.techpulse.rbac.entity.UserRole;
import com.techpulse.rbac.exception.DuplicateResourceException;
import com.techpulse.rbac.exception.ResourceNotFoundException;
import com.techpulse.rbac.repository.RoleRepository;
import com.techpulse.rbac.repository.UserRepository;
import com.techpulse.rbac.repository.UserRoleRepository;

@ExtendWith(MockitoExtension.class)
class UserRoleServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserRoleRepository userRoleRepository;

    @InjectMocks
    private UserRoleService userRoleService;

    @Test
    void assignRoleSuccessfully() {

        User user = Mockito.mock(User.class);
        Role role = Mockito.mock(Role.class);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(roleRepository.findById(2L)).thenReturn(Optional.of(role));
        when(userRoleRepository.existsByUserIdAndRoleId(1L, 2L))
                .thenReturn(false);

        userRoleService.assignRole(1L, 2L);

        verify(userRoleRepository).save(any(UserRole.class));
    }

    @Test
    void assignRoleShouldThrowExceptionWhenUserNotFound() {

        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> userRoleService.assignRole(1L, 2L));

        verify(userRoleRepository, never()).save(any(UserRole.class));
    }

    @Test
    void assignRoleShouldThrowExceptionWhenRoleNotFound() {

        User user = Mockito.mock(User.class);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(roleRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> userRoleService.assignRole(1L, 2L));

        verify(userRoleRepository, never()).save(any(UserRole.class));
    }

    @Test
    void assignRoleShouldThrowExceptionWhenAlreadyAssigned() {

        User user = Mockito.mock(User.class);
        Role role = Mockito.mock(Role.class);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(roleRepository.findById(2L)).thenReturn(Optional.of(role));
        when(userRoleRepository.existsByUserIdAndRoleId(1L, 2L))
                .thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> userRoleService.assignRole(1L, 2L));

        verify(userRoleRepository, never()).save(any(UserRole.class));
    }
}
