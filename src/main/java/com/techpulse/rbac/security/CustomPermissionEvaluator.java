
package com.techpulse.rbac.security;

import java.io.Serializable;

import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import com.techpulse.rbac.repository.UserRepository;

@Component
public class CustomPermissionEvaluator implements PermissionEvaluator {

    private final UserRepository userRepository;

    public CustomPermissionEvaluator(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public boolean hasPermission(
            Authentication authentication,
            Object targetDomainObject,
            Object permission) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || permission == null) {
            return false;
        }

        String username = authentication.getName();
        String permissionName = permission.toString();

        return userRepository.hasPermission(
                username, permissionName);
    }

    @Override
    public boolean hasPermission(
            Authentication authentication,
            Serializable targetId,
            String targetType,
            Object permission) {

        return hasPermission(
                authentication, targetId, permission);
    }
}
