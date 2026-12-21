package com.pabloperez.crm.auth.infrastructure.config;

import com.pabloperez.crm.auth.application.LoginService;
import com.pabloperez.crm.auth.application.RegisterUserService;
import com.pabloperez.crm.auth.domain.AccessTokenIssuer;
import com.pabloperez.crm.auth.domain.PasswordHasher;
import com.pabloperez.crm.auth.domain.UserRepository;
import com.pabloperez.crm.auth.infrastructure.security.JwtTokenIssuer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Clock;
import java.time.Duration;
import java.util.Base64;

@Configuration(proxyBeanMethods = false)
public class AuthConfig {

    @Bean
    RegisterUserService registerUserService(
            UserRepository userRepository,
            PasswordHasher passwordHasher) {

        return new RegisterUserService(userRepository, passwordHasher);
    }

    @Bean
    SecretKey jwtSigningKey(
            @Value("${app.jwt.secret-base64}") String secretBase64) {

        byte[] key = Base64.getDecoder().decode(secretBase64);

        if (key.length < 32) {
            throw new IllegalArgumentException(
                    "JWT signing key must contain at least 32 bytes"
            );
        }

        return new SecretKeySpec(key, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey jwtSigningKey) {
        return NimbusJwtEncoder.withSecretKey(jwtSigningKey)
                .algorithm(MacAlgorithm.HS256)
                .build();
    }

    @Bean
    AccessTokenIssuer accessTokenIssuer(
            JwtEncoder encoder,
            @Value("${app.jwt.expiration-minutes}") long minutes) {

        if (minutes <= 0) {
            throw new IllegalArgumentException(
                    "JWT expiration must be positive"
            );
        }

        return new JwtTokenIssuer(
                encoder,
                Clock.systemUTC(),
                Duration.ofMinutes(minutes)
        );
    }

    @Bean
    LoginService loginService(
            UserRepository userRepository,
            PasswordHasher passwordHasher,
            AccessTokenIssuer tokenIssuer) {

        return new LoginService(
                userRepository,
                passwordHasher,
                tokenIssuer
        );
    }
}