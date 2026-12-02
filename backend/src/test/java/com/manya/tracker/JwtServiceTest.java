package com.manya.tracker;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET =
            Base64.getEncoder().encodeToString("0123456789abcdef0123456789abcdef".getBytes());

    @Test
    void tokenRoundTripReturnsSameEmail() {
        JwtService jwt = new JwtService(SECRET, 60_000);
        String token = jwt.generateToken("manya@test.com");
        assertEquals("manya@test.com", jwt.extractEmail(token));
    }

    @Test
    void tamperedTokenIsRejected() {
        JwtService jwt = new JwtService(SECRET, 60_000);
        String token = jwt.generateToken("manya@test.com");
        assertThrows(JwtException.class, () -> jwt.extractEmail(token + "x"));
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService jwt = new JwtService(SECRET, -1_000);
        String token = jwt.generateToken("manya@test.com");
        assertThrows(JwtException.class, () -> jwt.extractEmail(token));
    }
}