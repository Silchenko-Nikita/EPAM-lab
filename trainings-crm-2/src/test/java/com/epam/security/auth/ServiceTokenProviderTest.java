package com.epam.security.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

class ServiceTokenProviderTest {
    private ServiceTokenProvider provider;
    private String secretB64;
    private final String issuer = "trainings-crm";
    private final String audience = "trainings-crm-aggregator";
    private final long ttlSeconds = 300;

    @BeforeEach
    void setUp() {
        byte[] key = new byte[32];
        new SecureRandom().nextBytes(key);
        secretB64 = Base64.getEncoder().encodeToString(key);

        provider = new ServiceTokenProvider();
        ReflectionTestUtils.setField(provider, "secret", secretB64);
        ReflectionTestUtils.setField(provider, "issuer", issuer);
        ReflectionTestUtils.setField(provider, "audience", audience);
        ReflectionTestUtils.setField(provider, "ttl", ttlSeconds);
    }

    @Test
    void getToken_generatesValidJwt_withExpectedClaims() {
        String token = provider.getToken();
        assertThat(token).isNotBlank();

        Claims claims = parse(token);

        assertThat(claims.getIssuer()).isEqualTo(issuer);
        assertThat(claims.getAudience()).isEqualTo(audience);
        assertThat(claims.getSubject()).isEqualTo("trainings-crm");
        assertThat(claims.get("scope")).isEqualTo("internal");
        assertThat(claims.getId()).isNotBlank();

        Date now = new Date();
        assertThat(claims.getIssuedAt()).isNotNull();
        assertThat(claims.getExpiration()).isAfter(now);

        long actualTtlSec = (claims.getExpiration().getTime() - claims.getIssuedAt().getTime()) / 1000;
        assertThat(actualTtlSec).isBetween(ttlSeconds - 2, ttlSeconds + 2);
    }

    @Test
    void getToken_usesCache_until30sBeforeExpiry() {
        String t1 = provider.getToken();
        String t2 = provider.getToken();
        assertThat(t2).isEqualTo(t1);

        Claims c1 = parse(t1);
        Claims c2 = parse(t2);
        assertThat(c2.getId()).isEqualTo(c1.getId());
    }

    @Test
    void getToken_regenerates_whenLessThan30sLeft() {
        String t1 = provider.getToken();

        long now = System.currentTimeMillis();
        long twentySecAhead = now + 20_000L;
        ReflectionTestUtils.setField(provider, "expMillis", twentySecAhead);

        String t2 = provider.getToken();
        assertThat(t2).isNotEqualTo(t1);

        Claims c2 = parse(t2);
        assertThat(c2.getExpiration().toInstant()).isAfter(Instant.ofEpochMilli(now));
    }

    @Test
    void getToken_isSynchronized_generatesSingleTokenForConcurrentCalls() throws Exception {
        int threads = 16;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            List<Callable<String>> tasks = IntStream.range(0, threads)
                    .mapToObj(i -> (Callable<String>) provider::getToken)
                    .toList();

            List<Future<String>> futures = pool.invokeAll(tasks);
            String first = futures.get(0).get();
            assertThat(first).isNotBlank();

            for (Future<String> f : futures) {
                assertThat(f.get()).isEqualTo(first);
            }
        } finally {
            pool.shutdownNow();
        }
    }

    private Claims parse(String jwt) {
        return Jwts.parserBuilder()
                .setSigningKey(Keys.hmacShaKeyFor(Base64.getDecoder().decode(secretB64)))
                .build()
                .parseClaimsJws(jwt)
                .getBody();
    }
}
