
package com.techpulse.rbac.config;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import com.techpulse.rbac.entity.Permission;
import com.techpulse.rbac.entity.Role;
import com.techpulse.rbac.entity.RolePermission;
import com.techpulse.rbac.entity.User;
import com.techpulse.rbac.entity.UserRole;
import com.techpulse.rbac.repository.PermissionRepository;
import com.techpulse.rbac.repository.RolePermissionRepository;
import com.techpulse.rbac.repository.RoleRepository;
import com.techpulse.rbac.repository.UserRepository;
import com.techpulse.rbac.repository.UserRoleRepository;

@ExtendWith(MockitoExtension.class)
class InitialDataInitializerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PermissionRepository permissionRepository;

    @Mock
    private UserRoleRepository userRoleRepository;

    @Mock
    private RolePermissionRepository rolePermissionRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private InitialDataInitializer initializer;

    @BeforeEach
    void setUp() {
        initializer = new InitialDataInitializer(
                userRepository,
                roleRepository,
                permissionRepository,
                userRoleRepository,
                rolePermissionRepository,
                passwordEncoder
        );

        ReflectionTestUtils.setField(initializer, "adminUsername", "admin");
        ReflectionTestUtils.setField(initializer, "adminPassword", "AdminPassword123");
        ReflectionTestUtils.setField(initializer, "testUsername", "testuser");
        ReflectionTestUtils.setField(initializer, "testPassword", "TestPassword123");
    }

    @Test
    void runCreatesInitialDataSuccessfully() {

        when(roleRepository.findByName(anyString()))
                .thenReturn(Optional.empty());

        when(permissionRepository.findByName(anyString()))
                .thenReturn(Optional.empty());

        when(userRepository.findByUsername(anyString()))
                .thenReturn(Optional.empty());

        when(roleRepository.save(any(Role.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(permissionRepository.save(any(Permission.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");

        when(rolePermissionRepository.existsByRoleIdAndPermissionId(any(), any()))
                .thenReturn(false);

        when(userRoleRepository.existsByUserIdAndRoleId(any(), any()))
                .thenReturn(false);

        initializer.run();

        verify(roleRepository, times(2)).save(any(Role.class));
        verify(permissionRepository, times(4)).save(any(Permission.class));
        verify(userRepository, times(2)).save(any(User.class));

        verify(rolePermissionRepository, times(3))
                .save(any(RolePermission.class));

        verify(userRoleRepository, times(2))
                .save(any(UserRole.class));

        verify(passwordEncoder, times(2)).encode(anyString());
    }

    @Test
    void runDoesNotCreateDuplicateData() {

        Role existingRole = mock(Role.class);
        Permission existingPermission = mock(Permission.class);
        User existingUser = mock(User.class);

        when(roleRepository.findByName(anyString()))
                .thenReturn(Optional.of(existingRole));

        when(permissionRepository.findByName(anyString()))
                .thenReturn(Optional.of(existingPermission));

        when(userRepository.findByUsername(anyString()))
                .thenReturn(Optional.of(existingUser));

        when(rolePermissionRepository.existsByRoleIdAndPermissionId(any(), any()))
                .thenReturn(true);

        when(userRoleRepository.existsByUserIdAndRoleId(any(), any()))
                .thenReturn(true);

        initializer.run();

        verify(roleRepository, never()).save(any(Role.class));
        verify(permissionRepository, never()).save(any(Permission.class));
        verify(userRepository, never()).save(any(User.class));
        verify(rolePermissionRepository, never()).save(any(RolePermission.class));
        verify(userRoleRepository, never()).save(any(UserRole.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void runThrowsExceptionWhenBootstrapCredentialsAreBlank() {

        ReflectionTestUtils.setField(initializer, "adminUsername", "");

        assertThrows(IllegalStateException.class, () -> initializer.run());
    }

    @Test
    void runThrowsExceptionWhenUsernamesAreSame() {

        ReflectionTestUtils.setField(initializer, "testUsername", "admin");

        assertThrows(IllegalStateException.class, () -> initializer.run());
    }

    @Test
    void runThrowsExceptionWhenPasswordsAreTooShort() {

        ReflectionTestUtils.setField(initializer, "adminPassword", "short");

        assertThrows(IllegalStateException.class, () -> initializer.run());
    }
}
