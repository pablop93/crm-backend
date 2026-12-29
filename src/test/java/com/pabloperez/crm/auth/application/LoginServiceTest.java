package com.pabloperez.crm.auth.application;

import com.pabloperez.crm.auth.domain.AccessTokenIssuer;
import com.pabloperez.crm.auth.domain.PasswordHasher;
import com.pabloperez.crm.auth.domain.Role;
import com.pabloperez.crm.auth.domain.User;
import com.pabloperez.crm.auth.domain.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginServiceTest {

    private static final String EMAIL = "user@example.com";
    private static final String PASSWORD = "  TestPassword123!  ";
    private static final String HASH = "stored-hash";
    private static final String DUMMY_HASH = "dummy-hash";

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordHasher passwordHasher;

    @Mock
    private AccessTokenIssuer tokenIssuer;

    private LoginService service;

    @BeforeEach
    void setUp() {
        when(passwordHasher.hash(anyString())).thenReturn(DUMMY_HASH);
        service = new LoginService(userRepository, passwordHasher, tokenIssuer);
    }

    @ParameterizedTest
    @EnumSource(Role.class)
    void issuesTokenForActiveUserWithCorrectPassword(Role role) {
        User user = User.create(EMAIL, HASH, role, null);

        LoginCommand command = new LoginCommand(
                "  User@Example.COM  ", PASSWORD
        );

        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(passwordHasher.matches(PASSWORD, HASH)).thenReturn(true);
        when(tokenIssuer.issue(user.getId(), role)).thenReturn("access-token");

        String token = service.login(command);

        assertThat(token).isEqualTo("access-token");

        verify(userRepository).findByEmail(EMAIL);
        verify(passwordHasher).matches(PASSWORD, HASH);
        verify(tokenIssuer).issue(user.getId(), role);
    }

    @Test
    void rejectsIncorrectPassword() {
        User user = User.create(EMAIL, HASH, Role.SALES, null);

        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(passwordHasher.matches(PASSWORD, HASH)).thenReturn(false);

        assertLoginRejected(HASH);
    }

    @Test
    void rejectsInactiveUserEvenWithCorrectPassword() {
        User user = User.restore(
                UUID.randomUUID(), EMAIL, HASH, Role.SALES, false, null
        );

        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(passwordHasher.matches(PASSWORD, HASH)).thenReturn(true);

        assertLoginRejected(HASH);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void rejectsUnknownEmailRegardlessOfDummyHashMatch(boolean matches) {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
        when(passwordHasher.matches(PASSWORD, DUMMY_HASH)).thenReturn(matches);

        assertLoginRejected(DUMMY_HASH);
    }

    private void assertLoginRejected(String expectedHash) {
        LoginCommand command = new LoginCommand(EMAIL, PASSWORD);

        assertThatThrownBy(() -> service.login(command))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Invalid credentials");

        verify(passwordHasher).matches(PASSWORD, expectedHash);
        verifyNoInteractions(tokenIssuer);
    }
}
