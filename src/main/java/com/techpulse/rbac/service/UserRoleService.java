
package com.techpulse.rbac.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.techpulse.rbac.entity.Role;
import com.techpulse.rbac.entity.User;
import com.techpulse.rbac.entity.UserRole;
import com.techpulse.rbac.exception.DuplicateResourceException;
import com.techpulse.rbac.exception.ResourceNotFoundException;
import com.techpulse.rbac.repository.RoleRepository;
import com.techpulse.rbac.repository.UserRepository;
import com.techpulse.rbac.repository.UserRoleRepository;

@Service
public class UserRoleService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;

    public UserRoleService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
    }

    @Transactional
    public void assignRole(Long userId, Long roleId) {

        // Find user
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "User not found with ID: " + userId));

        // Find role
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Role not found with ID: " + roleId));

        // Check duplicate assignment
        if (userRoleRepository
                .existsByUserIdAndRoleId(userId, roleId)) {

            throw new DuplicateResourceException(
                    "Role is already assigned to this user");
        }

        // Create mapping
        UserRole mapping = new UserRole(user, role);

        userRoleRepository.save(mapping);
    }
}
