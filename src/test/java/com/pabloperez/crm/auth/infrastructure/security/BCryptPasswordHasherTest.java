package com.pabloperez.crm.auth.infrastructure.security;

import com.pabloperez.crm.auth.domain.PasswordHasher;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BCryptPasswordHasherTest {

    private static final String PASSWORD = "TestPassword123!";

    private final PasswordHasher passwordHasher = new BCryptPasswordHasher();

    @Test
    void hashedPasswordMatchesOriginalPassword() {
        String hash = passwordHasher.hash(PASSWORD);

        assertThat(hash).isNotEqualTo(PASSWORD);
        assertThat(passwordHasher.matches(PASSWORD, hash)).isTrue();
    }

    @Test
    void rejectsIncorrectPassword() {
        String hash = passwordHasher.hash(PASSWORD);

        assertThat(passwordHasher.matches("WrongPassword", hash)).isFalse();
    }

    @Test
    void generatesDifferentHashesForTheSamePassword() {
        String firstHash = passwordHasher.hash(PASSWORD);
        String secondHash = passwordHasher.hash(PASSWORD);

        assertThat(firstHash).isNotEqualTo(secondHash);
        assertThat(passwordHasher.matches(PASSWORD, firstHash)).isTrue();
        assertThat(passwordHasher.matches(PASSWORD, secondHash)).isTrue();
    }
}
