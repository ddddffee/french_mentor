package com.frenchmentor.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.frenchmentor.common.error.ApiException;
import com.frenchmentor.user.User;
import com.frenchmentor.user.UserRole;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTests {

    @Test
    void generatedTokenCanBeValidated() throws Exception {
        User user = userWithId(42L);
        JwtService jwtService = new JwtService(
                new ObjectMapper(),
                Clock.fixed(Instant.parse("2026-08-16T00:00:00Z"), ZoneOffset.UTC),
                "test-secret",
                3600
        );

        String token = jwtService.generateToken(user);

        assertThat(jwtService.validateAndGetUserId(token)).isEqualTo(42L);
    }

    @Test
    void expiredTokenIsRejected() throws Exception {
        User user = userWithId(7L);
        ObjectMapper objectMapper = new ObjectMapper();
        JwtService issuer = new JwtService(
                objectMapper,
                Clock.fixed(Instant.parse("2026-08-16T00:00:00Z"), ZoneOffset.UTC),
                "test-secret",
                1
        );
        JwtService validator = new JwtService(
                objectMapper,
                Clock.fixed(Instant.parse("2026-08-16T00:00:02Z"), ZoneOffset.UTC),
                "test-secret",
                1
        );

        String token = issuer.generateToken(user);

        assertThatThrownBy(() -> validator.validateAndGetUserId(token))
                .isInstanceOf(ApiException.class);
    }

    private User userWithId(Long id) throws Exception {
        User user = new User();
        Field idField = User.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(user, id);
        user.setUsername("learner");
        user.setEmail("learner@example.com");
        user.setRole(UserRole.LEARNER);
        return user;
    }
}
