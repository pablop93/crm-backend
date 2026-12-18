package com.pabloperez.crm.auth.infrastructure.config;

import com.pabloperez.crm.auth.application.RegisterUserService;
import com.pabloperez.crm.auth.domain.PasswordHasher;
import com.pabloperez.crm.auth.domain.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class AuthConfig {

    @Bean
    RegisterUserService registerUserService(
            UserRepository userRepository,
            PasswordHasher passwordHasher) {

        return new RegisterUserService(userRepository, passwordHasher);
    }
}
