
package com.techpulse.rbac.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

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

@Profile("!test")
@Component
public class InitialDataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRoleRepository userRoleRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap.admin.username:}")
    private String adminUsername;

    @Value("${app.bootstrap.admin.password:}")
    private String adminPassword;

    @Value("${app.bootstrap.test-user.username:}")
    private String testUsername;

    @Value("${app.bootstrap.test-user.password:}")
    private String testPassword;

    public InitialDataInitializer(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PermissionRepository permissionRepository,
            UserRoleRepository userRoleRepository,
            RolePermissionRepository rolePermissionRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.userRoleRepository = userRoleRepository;
        this.rolePermissionRepository = rolePermissionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {

        if (adminUsername.isBlank() || adminPassword.isBlank()
                || testUsername.isBlank() || testPassword.isBlank()) {
            throw new IllegalStateException(
                "Configure all four RBAC bootstrap environment variables.");
        }

        if (adminUsername.equals(testUsername)) {
            throw new IllegalStateException(
                "Admin and test usernames must be different.");
        }

        if (adminPassword.length() < 12 || testPassword.length() < 12) {
            throw new IllegalStateException(
                "Bootstrap passwords must contain at least 12 characters.");
        }

        // Create roles
        Role adminRole = getOrCreateRole("ADMIN");
        Role userRole = getOrCreateRole("USER");

        // Create permissions
        Permission roleCreate = getOrCreatePermission("ROLE_CREATE");
        Permission permissionCreate =
                getOrCreatePermission("PERMISSION_CREATE");
        Permission roleAssign = getOrCreatePermission("ROLE_ASSIGN");
        Permission secureDataRead =
                getOrCreatePermission("SECURE_DATA_READ");

        // Assign permissions to ADMIN
        assignPermission(adminRole, roleCreate);
        assignPermission(adminRole, permissionCreate);
        assignPermission(adminRole, roleAssign);

        // Ensure secure data permission exists but is not
        // automatically assigned to USER.

        // Create users
        User admin = getOrCreateUser(adminUsername, adminPassword);
        User testUser = getOrCreateUser(testUsername, testPassword);

        // Assign roles to users
        assignRole(admin, adminRole);
        assignRole(testUser, userRole);
    }

    private Role getOrCreateRole(String name) {
        return roleRepository.findByName(name)
                .orElseGet(() -> roleRepository.save(new Role(name)));
    }

    private Permission getOrCreatePermission(String name) {
        return permissionRepository.findByName(name)
                .orElseGet(() ->
                    permissionRepository.save(new Permission(name)));
    }

    private User getOrCreateUser(String username, String password) {

        return userRepository.findByUsername(username)
                .orElseGet(() -> userRepository.save(
                    new User(username, passwordEncoder.encode(password))
                ));
    }

    private void assignPermission(Role role, Permission permission) {

        if (!rolePermissionRepository.existsByRoleIdAndPermissionId(
                role.getId(), permission.getId())) {

            rolePermissionRepository.save(
                new RolePermission(role, permission));
        }
    }

    private void assignRole(User user, Role role) {

        if (!userRoleRepository.existsByUserIdAndRoleId(
                user.getId(), role.getId())) {

            userRoleRepository.save(new UserRole(user, role));
        }
    }
}
