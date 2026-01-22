package com.booknplay.auth.security;

import com.booknplay.auth.domain.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.io.DecodingException;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Component
public class JwtService {

    private final SecretKey secretKey;
    private final String issuer;
    private final long expiryMinutes;
    private final long allowedClockSkewSeconds;

    public JwtService(
            @Value("${booknplay.security.jwt.secret}") String secret,
            @Value("${booknplay.security.jwt.issuer}") String issuer,
            @Value("${booknplay.security.jwt.expiry-minutes}") long expiryMinutes,
            @Value("${booknplay.security.jwt.allowed-clock-skew}") long allowedClockSkewSeconds) {
        this.secretKey = buildSecretKey(secret);
        this.issuer = issuer;
        this.expiryMinutes = expiryMinutes;
        this.allowedClockSkewSeconds = allowedClockSkewSeconds;
    }

    public String generateToken(Long userId, String email, Role role) {
        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(expiryMinutes * 60);
        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .setIssuer(issuer)
                .setAudience("booknplay-clients")
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(expiry))
                .addClaims(Map.of(
                        "email", email,
                        "role", role.name()
                ))
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setAllowedClockSkewSeconds(allowedClockSkewSeconds)
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private SecretKey buildSecretKey(String secret) {
        byte[] keyBytes = decodeSecret(secret);
        if (keyBytes.length < 32) {
            try {
                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                keyBytes = digest.digest(keyBytes);
            } catch (NoSuchAlgorithmException e) {
                throw new IllegalStateException("SHA-256 algorithm not available", e);
            }
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }

    private byte[] decodeSecret(String secret) {
        try {
            return Decoders.BASE64.decode(secret);
        } catch (IllegalArgumentException | DecodingException ex) {
            return secret.getBytes(StandardCharsets.UTF_8);
        }
    }
}

