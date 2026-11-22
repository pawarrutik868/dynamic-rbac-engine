
package com.techpulse.rbac.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.techpulse.rbac.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    @Query("""
        SELECT CASE WHEN COUNT(rp) > 0 THEN true ELSE false END
        FROM UserRole ur
        JOIN ur.role r
        JOIN RolePermission rp ON rp.role.id = r.id
        JOIN rp.permission p
        WHERE ur.user.username = :username
          AND ur.user.enabled = true
          AND p.name = :permission
        """)
    boolean hasPermission(
            @Param("username") String username,
            @Param("permission") String permission);
}
