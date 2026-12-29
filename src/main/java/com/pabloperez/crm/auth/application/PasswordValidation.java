package com.pabloperez.crm.auth.application;

import java.nio.charset.StandardCharsets;

final class PasswordValidation {

    private static final int MAX_PASSWORD_BYTES = 72;

    private PasswordValidation() {
    }

    static void validate(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw new IllegalArgumentException("Password must not exceed 72 bytes");
        }
    }
}
