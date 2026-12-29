package com.pabloperez.crm.auth.application;

import com.pabloperez.crm.auth.domain.PasswordHasher;
import com.pabloperez.crm.auth.domain.Role;
import com.pabloperez.crm.auth.domain.User;
import com.pabloperez.crm.auth.domain.UserRepository;
import com.pabloperez.crm.shared.error.BusinessRuleException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisterUserServiceTest {

    private static final String EMAIL = "sales@example.com";
    private static final String PASSWORD = "TestPassword123!";
    private static final String HASH = "test-password-hash";

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordHasher passwordHasher;

    @InjectMocks
    private RegisterUserService service;

    @Captor
    private ArgumentCaptor<User> userCaptor;

    @ParameterizedTest
    @EnumSource(Role.class)
    void registersAnActiveUserWithTheRequestedRole(Role role) {
        RegisterUserCommand command = new RegisterUserCommand(
                "  Sales@Example.COM  ", PASSWORD, role
        );

        when(passwordHasher.hash(PASSWORD)).thenReturn(HASH);
        when(userRepository.save(any(User.class))).thenAnswer(returnsFirstArg());

        UUID id = service.register(command);

        verify(passwordHasher).hash(PASSWORD);
        verify(userRepository).save(userCaptor.capture());

        User user = userCaptor.getValue();

        assertThat(id).isNotNull().isEqualTo(user.getId());
        assertThat(user.getEmail()).isEqualTo(EMAIL);
        assertThat(user.getPasswordHash()).isEqualTo(HASH);
        assertThat(user.getRole()).isEqualTo(role);
        assertThat(user.isActive()).isTrue();
        assertThat(user.getManagerId()).isNull();
    }

    @Test
    void propagatesDuplicateEmailError() {
        RegisterUserCommand command = new RegisterUserCommand(
                EMAIL, PASSWORD, Role.SALES
        );

        BusinessRuleException error =
                new BusinessRuleException("Email is already registered");

        when(passwordHasher.hash(PASSWORD)).thenReturn(HASH);
        when(userRepository.save(any(User.class))).thenThrow(error);

        assertThatThrownBy(() -> service.register(command))
                .isSameAs(error);
    }

    @Test
    void doesNotSaveUserWhenHashingFails() {
        RegisterUserCommand command = new RegisterUserCommand(
                EMAIL, PASSWORD, Role.SALES
        );

        IllegalStateException error = new IllegalStateException("Hashing failed");

        when(passwordHasher.hash(PASSWORD)).thenThrow(error);

        assertThatThrownBy(() -> service.register(command))
                .isSameAs(error);

        verifyNoInteractions(userRepository);
    }
}