package io.github.mmustafademirhann.taskmanager.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String SECRET = Base64.getEncoder()
        .encodeToString("a-test-secret-key-of-at-least-32-bytes!!"
            .getBytes(StandardCharsets.UTF_8));

    private static final String OTHER_SECRET = Base64.getEncoder()
        .encodeToString("another-secret-key-of-at-least-32-bytes"
            .getBytes(StandardCharsets.UTF_8));

    private final JwtService jwtService =
        new JwtService(SECRET, 3_600_000L);

    @Test
    void generatedTokenRoundTripsSubject() {
        String token =
            jwtService.generateToken("jane@example.com");

        assertThat(jwtService.extractSubject(token))
            .contains("jane@example.com");
    }

    @Test
    void malformedTokenYieldsEmpty() {
        assertThat(jwtService.extractSubject("not-a-jwt"))
            .isEmpty();
    }

    @Test
    void tokenSignedWithDifferentKeyIsRejected() {
        JwtService other = new JwtService(OTHER_SECRET, 3_600_000L);
        String forged = other.generateToken("jane@example.com");

        assertThat(jwtService.extractSubject(forged)).isEmpty();
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService shortLived = new JwtService(SECRET, -1_000L);
        String expired =
            shortLived.generateToken("jane@example.com");

        assertThat(jwtService.extractSubject(expired)).isEmpty();
    }
}
