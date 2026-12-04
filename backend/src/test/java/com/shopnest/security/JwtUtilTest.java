package com.shopnest.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class JwtUtilTest {
    private final String key = UUID.randomUUID().toString();
    private final JwtUtil tokens = new JwtUtil(key, 60000);

    @Test
    void signingKeyAndLifetimeMustBeConfigured() {
        assertThatIllegalStateException().isThrownBy(() -> new JwtUtil("", 60000));
        assertThatIllegalStateException().isThrownBy(() -> new JwtUtil(key, 0));
    }

    @Test
    void onlyTokensForThisServiceAndTimeWindowAreAccepted() {
        assertThat(tokens.extractEmail(tokens.generateToken("buyer@example.test"))).isEqualTo("buyer@example.test");
        Instant future = Instant.now().plusSeconds(60);
        assertRejected("other", "commerce-storefront", future, key);
        assertRejected("commerce-api", "other", future, key);
        assertRejected("commerce-api", "commerce-storefront", Instant.now().minusSeconds(10), key);
        assertRejected("commerce-api", "commerce-storefront", future, UUID.randomUUID().toString());
    }

    private void assertRejected(String issuer, String audience, Instant expiry, String signingKey) {
        String token = JWT.create().withIssuer(issuer).withAudience(audience).withSubject("buyer@example.test")
                .withExpiresAt(expiry).sign(Algorithm.HMAC256(signingKey));
        assertThatThrownBy(() -> tokens.extractEmail(token)).isInstanceOf(JWTVerificationException.class);
    }
}
