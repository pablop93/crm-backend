package com.pabloperez.crm.auth.infrastructure.security;

import com.pabloperez.crm.auth.domain.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtTokenIssuerTest {

    private static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    private KeyGenerator keyGenerator;
    private JwtEncoder encoder;
    private JwtDecoder decoder;

    @BeforeEach
    void setUp() throws NoSuchAlgorithmException {
        keyGenerator = KeyGenerator.getInstance("HmacSHA256");
        keyGenerator.init(256);
        SecretKey key = keyGenerator.generateKey();

        encoder = NimbusJwtEncoder.withSecretKey(key)
                .algorithm(MacAlgorithm.HS256)
                .build();

        decoder = decoderFor(key);
    }

    @ParameterizedTest
    @EnumSource(Role.class)
    void includesUserIdAndRole(Role role) {
        UUID userId = UUID.randomUUID();

        JwtTokenIssuer issuer = new JwtTokenIssuer(
                encoder, CLOCK, Duration.ofHours(1)
        );

        String token = issuer.issue(userId, role);
        Jwt jwt = decoder.decode(token);

        assertThat(jwt.getSubject()).isEqualTo(userId.toString());
        assertThat(jwt.getClaimAsString("role")).isEqualTo(role.name());
    }

    @ParameterizedTest
    @CsvSource({
            "60, 2026-01-01T11:00:00Z",
            "15, 2026-01-01T10:15:00Z"
    })
    void usesConfiguredLifetime(int minutes, String expectedExpiration) {
        JwtTokenIssuer issuer = new JwtTokenIssuer(
                encoder, CLOCK, Duration.ofMinutes(minutes)
        );

        String token = issuer.issue(UUID.randomUUID(), Role.SALES);
        Jwt jwt = decoder.decode(token);

        assertThat(jwt.getIssuedAt()).isEqualTo(NOW);
        assertThat(jwt.getExpiresAt()).isEqualTo(Instant.parse(expectedExpiration));
    }

    @Test
    void signsWithHS256UsingTheConfiguredKey() {
        JwtTokenIssuer issuer = new JwtTokenIssuer(
                encoder, CLOCK, Duration.ofHours(1)
        );

        JwtDecoder otherDecoder = decoderFor(keyGenerator.generateKey());

        String token = issuer.issue(UUID.randomUUID(), Role.SALES);

        assertThat(decoder.decode(token).getHeaders())
                .containsEntry("alg", "HS256");

        assertThatThrownBy(() -> otherDecoder.decode(token))
                .isInstanceOf(BadJwtException.class);
    }

    private JwtDecoder decoderFor(SecretKey key) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(key)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        JwtTimestampValidator timestamps = new JwtTimestampValidator(Duration.ZERO);
        timestamps.setClock(CLOCK);
        decoder.setJwtValidator(timestamps);

        return decoder;
    }
}