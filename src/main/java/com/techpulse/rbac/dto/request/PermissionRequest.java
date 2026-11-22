
package com.techpulse.rbac.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PermissionRequest(

    @NotBlank(message = "Permission name is required")
    @Size(min = 2, max = 100)
    @Pattern(
        regexp = "^[A-Za-z][A-Za-z0-9_]*$",
        message = "Permission name must contain only letters, numbers or underscores"
    )
    String name

) {}
