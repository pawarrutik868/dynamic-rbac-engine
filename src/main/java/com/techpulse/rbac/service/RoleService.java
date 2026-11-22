
package com.techpulse.rbac.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.techpulse.rbac.dto.request.RoleRequest;
import com.techpulse.rbac.entity.Role;
import com.techpulse.rbac.exception.DuplicateResourceException;
import com.techpulse.rbac.repository.RoleRepository;

@Service
public class RoleService {

    private final RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Transactional
    public Role createRole(RoleRequest request) {

        String roleName = request.name()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (roleRepository.existsByName(roleName)) {
            throw new DuplicateResourceException(
                    "Role already exists: " + roleName);
        }

        Role role = new Role(roleName);

        return roleRepository.save(role);
    }

    @Transactional(readOnly = true)
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }
}
