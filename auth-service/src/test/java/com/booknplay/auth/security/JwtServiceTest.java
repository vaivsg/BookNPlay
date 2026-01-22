package com.booknplay.auth.security;

import com.booknplay.auth.domain.Role;
import io.jsonwebtoken.Claims;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService("change-me", "booknplay-auth", 120, 30);

    @Test
    void generateTokenShouldPreserveStandardAndCustomClaims() {
        String token = jwtService.generateToken(42L, "admin@booknplay.com", Role.ADMIN);

        Claims claims = jwtService.parseClaims(token);

        assertEquals("42", claims.getSubject());
        assertEquals("booknplay-auth", claims.getIssuer());
        assertEquals("booknplay-clients", claims.getAudience());
        assertEquals("admin@booknplay.com", claims.get("email", String.class));
        assertEquals("ADMIN", claims.get("role", String.class));
    }
}

