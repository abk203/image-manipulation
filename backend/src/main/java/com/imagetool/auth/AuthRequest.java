package com.imagetool.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AuthRequest(
        @NotBlank
        @Pattern(regexp = "[A-Za-z0-9_.-]{3,32}", message = "must be 3-32 letters, digits, '.', '_' or '-'")
        String username,
        @NotBlank @Size(min = 8, max = 72, message = "must be 8-72 characters")
        String password) {}
