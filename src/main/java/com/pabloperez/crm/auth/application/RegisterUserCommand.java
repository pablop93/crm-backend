package com.pabloperez.crm.auth.application;

import com.pabloperez.crm.auth.domain.Role;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

public record RegisterUserCommand(String email, String password, Role role) {

    private static final int MAX_PASSWORD_BYTES = 72;

    public RegisterUserCommand {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw new IllegalArgumentException("Password must not exceed 72 bytes");
        }

        Objects.requireNonNull(role, "Role is required");
    }

    @Override
    public String toString() {
        return "RegisterUserCommand[role=" + role + "]";
    }
}
