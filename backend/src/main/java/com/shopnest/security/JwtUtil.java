package com.shopnest.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

@Component
public class JwtUtil {
    private static final String ISSUER = "commerce-api";
    private static final String AUDIENCE = "commerce-storefront";
    private final Algorithm algorithm;
    private final JWTVerifier verifier;
    private final long expirationMs;

    public JwtUtil(@Value("${jwt.secret}") String secret, @Value("${jwt.expiration-ms}") long expirationMs) {
        if (secret.isBlank() || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("Configure a random JWT signing key of at least 32 bytes");
        }
        if (expirationMs < 1000 || expirationMs > 3600000) {
            throw new IllegalStateException("JWT lifetime must be between one second and one hour");
        }
        this.algorithm = Algorithm.HMAC256(secret);
        this.expirationMs = expirationMs;
        this.verifier = JWT.require(algorithm).withIssuer(ISSUER).withAudience(AUDIENCE)
                .withClaimPresence("exp").withClaimPresence("sub").build();
    }

    public String generateToken(String email) {
        Instant now = Instant.now();
        return JWT.create().withIssuer(ISSUER).withAudience(AUDIENCE).withSubject(email)
                .withIssuedAt(now).withExpiresAt(now.plusMillis(expirationMs)).sign(algorithm);
    }

    public String extractEmail(String token) {
        return verifier.verify(token).getSubject();
    }
}
