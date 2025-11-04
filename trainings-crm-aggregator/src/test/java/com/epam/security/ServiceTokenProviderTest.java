package com.epam.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

class ServiceTokenProviderTest {

    private ServiceTokenProvider provider;
    private String secretB64;
    private SecretKey key;

    private final String ISSUER   = "test-issuer";
    private final String AUDIENCE = "test-audience";

    @BeforeEach
    void setUp() {
        byte[] secret = new byte[32];
        new SecureRandom().nextBytes(secret);
        secretB64 = Base64.getEncoder().encodeToString(secret);
        key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(secretB64));

        provider = new ServiceTokenProvider();
        ReflectionTestUtils.setField(provider, "secretB64",   secretB64);
        ReflectionTestUtils.setField(provider, "issuer",      ISSUER);
        ReflectionTestUtils.setField(provider, "audience",    AUDIENCE);
        ReflectionTestUtils.setField(provider, "ttlSeconds",  120L);
    }

    @Test
    void getToken_issuesSignedJwt_withExpectedClaims() {
        String token = provider.getToken();

        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();

        assertThat(claims.getIssuer()).isEqualTo(ISSUER);
        assertThat(claims.getAudience()).isEqualTo(AUDIENCE);
        assertThat(claims.getSubject()).isEqualTo("trainings-crm");
        assertThat(claims.get("scope")).isEqualTo("internal");
        assertThat(claims.getId()).isNotBlank();
        assertThat(claims.getIssuedAt()).isNotNull();
        assertThat(claims.getExpiration()).isAfter(claims.getIssuedAt());
        assertThat(claims.getExpiration().getTime() - claims.getIssuedAt().getTime())
                .isBetween(1000L, Duration.ofSeconds(121).toMillis());
    }

    @Test
    void getToken_isCached_until30sBeforeExpiry() {
        String first = provider.getToken();
        String second = provider.getToken();
        assertThat(second).isSameAs(first);
    }

    @Test
    void getToken_refreshes_whenLessThan30sLeft() {
        String first = provider.getToken();

        long now = System.currentTimeMillis();
        ReflectionTestUtils.setField(provider, "expMillis", now + 20_000);
        String second = provider.getToken();

        assertThat(second).isNotEqualTo(first);
    }

    @Test
    void getToken_isThreadSafe_andReturnsSameCachedTokenInParallel() throws Exception {
        String warmup = provider.getToken();

        var pool = Executors.newFixedThreadPool(8);
        try {
            List<Callable<String>> calls = List.of(
                    provider::getToken, provider::getToken, provider::getToken, provider::getToken,
                    provider::getToken, provider::getToken, provider::getToken, provider::getToken
            );
            List<Future<String>> results = pool.invokeAll(calls);
            Set<String> distinct = results.stream()
                    .map(f -> {
                        try { return f.get(); } catch (Exception e) { throw new RuntimeException(e); }
                    })
                    .collect(java.util.stream.Collectors.toSet());

            assertThat(distinct).hasSize(1);
            assertThat(distinct.iterator().next()).isEqualTo(warmup);
        } finally {
            pool.shutdownNow();
        }
    }
}
