package com.hm.auth_service.security;

import com.hm.auth_service.entities.Role;
import com.hm.auth_service.entities.User;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    private JwtService jwtService;
    private final String secret = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789-abcdefghijklmnopqrstuvwxyz";

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(secret, 900, 604800, "hospital-auth");
    }

    @Test
    void accessTokenContainsUserClaimsAndRoles() {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setEmail("doctor@example.com");
        user.setRoles(java.util.Set.of(Role.builder().name("ROLE_ADMIN").build()));

        String token = jwtService.generateAccessToken(user);

        assertEquals(user.getId(), jwtService.getUserId(token));
        assertEquals("doctor@example.com", jwtService.getEmail(token));
        assertEquals(java.util.List.of("ROLE_ADMIN"), jwtService.getRoles(token));
        assertTrue(jwtService.isAccessToken(token));
        assertFalse(jwtService.isRefreshToken(token));
        assertEquals("hospital-auth", jwtService.parse(token).getPayload().getIssuer());
    }

    @Test
    void refreshTokenIsDistinguishedFromAccessToken() {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setEmail("user@example.com");

        String token = jwtService.generateRefreshToken(user, "refresh-jti");

        assertTrue(jwtService.isRefreshToken(token));
        assertFalse(jwtService.isAccessToken(token));
        assertEquals("refresh-jti", jwtService.getJti(token));
    }

    @Test
    void expiredTokenHandlingThrowsExpiredJwtException() {
        JwtService shortLived = new JwtService(secret, -1, -1, "hospital-auth");
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setEmail("expired@example.com");

        String token = shortLived.generateAccessToken(user);

        assertThrows(ExpiredJwtException.class, () -> shortLived.parse(token));
    }
}
