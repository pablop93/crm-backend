package com.pabloperez.crm.auth.application;

import com.pabloperez.crm.auth.domain.Role;

import java.util.Objects;

public record RegisterUserCommand(String email, String password, Role role) {

    public RegisterUserCommand {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        PasswordValidation.validate(password);
        Objects.requireNonNull(role, "Role is required");
    }

    @Override
    public String toString() {
        return "RegisterUserCommand[role=" + role + "]";
    }
}