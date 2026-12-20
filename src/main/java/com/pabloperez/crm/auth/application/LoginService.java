package com.pabloperez.crm.auth.application;

import com.pabloperez.crm.auth.domain.AccessTokenIssuer;
import com.pabloperez.crm.auth.domain.PasswordHasher;
import com.pabloperez.crm.auth.domain.User;
import com.pabloperez.crm.auth.domain.UserRepository;

import java.util.Optional;

public final class LoginService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final AccessTokenIssuer tokenIssuer;
    private final String dummyPasswordHash;

    public LoginService(UserRepository userRepository,
                        PasswordHasher passwordHasher,
                        AccessTokenIssuer tokenIssuer) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.tokenIssuer = tokenIssuer;
        this.dummyPasswordHash = passwordHasher.hash("dummy-password");
    }

    public String login(LoginCommand command) {
        Optional<User> candidate = userRepository.findByEmail(command.email());

        String expectedHash = candidate.map(User::getPasswordHash)
                .orElse(dummyPasswordHash);

        if (!passwordHasher.matches(command.password(), expectedHash)) {
            throw new InvalidCredentialsException();
        }

        User user = candidate.filter(User::isActive)
                .orElseThrow(InvalidCredentialsException::new);

        return tokenIssuer.issue(user.getId(), user.getRole());
    }
}
