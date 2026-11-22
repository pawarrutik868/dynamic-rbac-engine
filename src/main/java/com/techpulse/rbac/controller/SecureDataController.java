
package com.techpulse.rbac.controller;

import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SecureDataController {

    @GetMapping("/secure-data")
    @PreAuthorize("hasPermission(null, 'SECURE_DATA_READ')")
    public Map<String, String> getSecureData() {

        return Map.of(
            "message", "Access granted to secure data",
            "status", "SUCCESS"
        );
    }
}
