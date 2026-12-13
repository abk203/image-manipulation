package com.imagetool.security;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET = "test-secret-that-is-at-least-32-bytes-long";
    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

    private JwtService at(Instant instant) {
        return new JwtService(SECRET, Duration.ofMinutes(30), Clock.fixed(instant, ZoneOffset.UTC));
    }

    @Test
    void issuedTokenVerifiesToUsername() {
        JwtService jwt = at(NOW);
        assertEquals("alice", jwt.verify(jwt.issue("alice")).orElseThrow());
    }

    @Test
    void expiredTokenIsRejected() {
        String token = at(NOW).issue("alice");
        assertTrue(at(NOW.plus(Duration.ofMinutes(31))).verify(token).isEmpty());
    }

    @Test
    void tokenSignedWithOtherKeyIsRejected() {
        JwtService other = new JwtService("another-secret-that-is-at-least-32-bytes", Duration.ofMinutes(30),
                Clock.fixed(NOW, ZoneOffset.UTC));
        assertTrue(at(NOW).verify(other.issue("alice")).isEmpty());
    }

    @Test
    void tamperedTokenIsRejected() {
        String token = at(NOW).issue("alice");
        String tampered = token.substring(0, token.length() - 2) + (token.endsWith("A") ? "BB" : "AA");
        assertTrue(at(NOW).verify(tampered).isEmpty());
    }

    @Test
    void garbageIsRejected() {
        assertTrue(at(NOW).verify("not-a-jwt").isEmpty());
        assertTrue(at(NOW).verify("").isEmpty());
    }

    @Test
    void shortSecretIsRefused() {
        assertThrows(IllegalStateException.class,
                () -> new JwtService("short", Duration.ofMinutes(1), Clock.systemUTC()));
    }

    @Test
    void reportsTtl() {
        assertEquals(1800, at(NOW).ttlSeconds());
    }
}
