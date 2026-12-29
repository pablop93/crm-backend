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

import com.pabloperez.crm.auth.domain.Role;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.util.Arrays;
import java.util.UUID;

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
    JwtDecoder jwtDecoder(SecretKey jwtSigningKey, Clock jwtClock) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(jwtSigningKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        JwtTimestampValidator timestamps = new JwtTimestampValidator(Duration.ZERO);
        timestamps.setClock(jwtClock);
        timestamps.setAllowEmptyExpiryClaim(false);

        JwtClaimValidator<Object> subject =
                new JwtClaimValidator<>("sub", AuthConfig::isValidUserId);

        JwtClaimValidator<Object> role =
                new JwtClaimValidator<>("role", AuthConfig::isValidRole);

        decoder.setJwtValidator(
                JwtValidators.createDefaultWithValidators(timestamps, subject, role)
        );

        return decoder;
    }

    @Bean
    AccessTokenIssuer accessTokenIssuer(
            JwtEncoder encoder,
            Clock jwtClock,
            @Value("${app.jwt.expiration-minutes}") long minutes) {

        if (minutes <= 0) {
            throw new IllegalArgumentException(
                    "JWT expiration must be positive"
            );
        }

        return new JwtTokenIssuer(
                encoder,
                jwtClock,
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

    @Bean
    Clock jwtClock() {
        return Clock.systemUTC();
    }

    private static boolean isValidUserId(Object value) {
        if (!(value instanceof String subject)) {
            return false;
        }

        try {
            return UUID.fromString(subject).toString().equalsIgnoreCase(subject);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static boolean isValidRole(Object value) {
        return Arrays.stream(Role.values())
                .anyMatch(role -> role.name().equals(value));
    }
}