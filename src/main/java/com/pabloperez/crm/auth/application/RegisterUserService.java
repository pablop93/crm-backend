package com.pabloperez.crm.auth.application;

import com.pabloperez.crm.auth.domain.PasswordHasher;
import com.pabloperez.crm.auth.domain.User;
import com.pabloperez.crm.auth.domain.UserRepository;

import java.util.UUID;

public final class RegisterUserService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public RegisterUserService(UserRepository userRepository,
                               PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    public UUID register(RegisterUserCommand command) {
        String passwordHash = passwordHasher.hash(command.password());

        User user = User.create(
                command.email(),
                passwordHash,
                command.role(),
                null
        );

        return userRepository.save(user).getId();
    }
}
