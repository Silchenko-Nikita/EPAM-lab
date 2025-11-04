package com.epam.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Header;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    private static final String SECRET = "0123456789abcdef0123456789abcdef";
    private static final String OTHER_SECRET = "fedcba9876543210fedcba9876543210";

    @Test
    void createToken_containsStandardClaims_andCustomClaims() {
        long expSeconds = 60;
        JwtService service = new JwtService(SECRET, expSeconds);
        String subject = "John";
        Map<String, Object> claims = Map.of("roles", List.of("USER", "ADMIN"));

        long before = System.currentTimeMillis();

        String token = service.createToken(subject, claims);
        long after = System.currentTimeMillis();

        Jws<Claims> jws = service.parse(token);
        Claims body = jws.getBody();
        Header<?> header = jws.getHeader();

        assertEquals("HS256", header.get("alg"));

        assertEquals(subject, body.getSubject());
        assertNotNull(body.getId());
        assertNotNull(body.getIssuedAt());
        assertNotNull(body.getExpiration());

        long iat = body.getIssuedAt().getTime();
        long exp = body.getExpiration().getTime();
        long delta = exp - iat;

        long expected = expSeconds * 1000L;
        assertTrue(Math.abs(delta - expected) <= 250);
        assertTrue(exp > System.currentTimeMillis());

        List<String> roles = (List<String>) body.get("roles");
        assertEquals(List.of("USER", "ADMIN"), roles);
    }

    @Test
    void parse_withCorrectKey_returnsClaims() {
        JwtService service = new JwtService(SECRET, 120);
        String token = service.createToken("Alice", Map.of("roles", List.of("USER")));

        Jws<Claims> jws = service.parse(token);
        assertEquals("Alice", jws.getBody().getSubject());
        assertEquals(List.of("USER"), jws.getBody().get("roles"));
    }

    @Test
    void parse_withWrongKey_throwsSignatureException() {
        JwtService serviceGood = new JwtService(SECRET, 120);
        JwtService serviceBad  = new JwtService(OTHER_SECRET, 120);

        String token = serviceGood.createToken("Bob", Map.of());

        assertThrows(JwtException.class, () -> serviceBad.parse(token));
    }

    @Test
    void parse_expiredToken_throwsExpiredJwtException() throws InterruptedException {
        JwtService shortLived = new JwtService(SECRET, 1);
        String token = shortLived.createToken("eve", Map.of());

        Thread.sleep(1100);

        assertThrows(ExpiredJwtException.class, () -> shortLived.parse(token));
    }
}
