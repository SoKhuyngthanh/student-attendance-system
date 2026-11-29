package com.attendance.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

@Component
public class JwtUtil {
    private final SecretKey key;
    private final long expiration;

    public JwtUtil(@Value("${jwt.secret}") String secret, @Value("${jwt.expiration}") long expiration) {
        this.key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));
        this.expiration = expiration;
    }

    public String generateToken(Long userId, String username, String role, String maTruong) {
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username", username)
                .claim("role", role)
                .claim("maTruong", maTruong)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key)
                .compact();
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    public Long extractUserId(String token) { return Long.parseLong(extractAllClaims(token).getSubject()); }
    public String extractUsername(String token) { return extractAllClaims(token).get("username", String.class); }
    public String extractRole(String token) { return extractAllClaims(token).get("role", String.class); }
    public String extractMaTruong(String token) { return extractAllClaims(token).get("maTruong", String.class); }

    public boolean validateToken(String token) {
        try { extractAllClaims(token); return true; } catch (Exception e) { return false; }
    }
}
