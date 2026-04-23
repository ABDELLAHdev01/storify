package com.storify.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SignupRequest(
        @NotBlank @Size(max = 100) String businessName,
        @NotBlank @Pattern(regexp = "^[a-z0-9][a-z0-9-]{1,98}[a-z0-9]$",
                message = "subdomain must be lowercase alphanumeric (dashes allowed, 3-100 chars)")
        String subdomain,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6, max = 255) String password
) {}
