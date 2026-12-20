package com.pabloperez.crm.auth.domain;

import com.pabloperez.crm.shared.error.BusinessRuleException;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public final class User {

    private final UUID id;
    private final String email;
    private final String passwordHash;
    private final Role role;
    private final boolean active;
    private final UUID managerId;

    private User(UUID id, String email, String passwordHash, Role role,
                 boolean active, UUID managerId) {
        this.id = Objects.requireNonNull(id, "id is required");
        this.email = normalizeEmail(email);
        this.passwordHash = requireText(passwordHash, "passwordHash is required");
        this.role = Objects.requireNonNull(role, "role is required");

        if (managerId != null && role != Role.SALES) {
            throw new BusinessRuleException("Only sales users can have a manager");
        }

        this.active = active;
        this.managerId = managerId;
    }

    public static User create(String email, String passwordHash, Role role,
                              UUID managerId) {
        return new User(UUID.randomUUID(), email, passwordHash, role, true, managerId);
    }

    public static User restore(UUID id, String email, String passwordHash, Role role,
                               boolean active, UUID managerId) {
        return new User(id, email, passwordHash, role, active, managerId);
    }

    public static String normalizeEmail(String email) {
        return requireText(email, "email is required")
                .strip()
                .toLowerCase(Locale.ROOT);
    }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }

    public UUID getManagerId() {
        return managerId;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || (other instanceof User user && id.equals(user.id));
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}