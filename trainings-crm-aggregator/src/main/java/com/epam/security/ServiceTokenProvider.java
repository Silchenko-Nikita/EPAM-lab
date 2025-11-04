package com.epam.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ServiceTokenProvider {
    @Value("${security.jwt.secret}")
    private String secretB64;

    @Value("${security.jwt.issuer}")
    private String issuer;

    @Value("${security.jwt.audience}")
    private String audience;

    @Value("${security.jwt.ttl-seconds:300}")
    private long ttlSeconds;

    private volatile String cached;
    private volatile long expMillis;

    public synchronized String getToken() {
        long now = System.currentTimeMillis();
        if (cached != null && now < expMillis - 30_000) {
            return cached;
        }
        SecretKey key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(secretB64));
        Date iat = new Date(now);
        Date exp = new Date(now + ttlSeconds * 1000);

        String token = Jwts.builder()
                .setIssuer(issuer)
                .setAudience(audience)
                .setSubject("trainings-crm")
                .claim("scope", "internal")
                .setId(UUID.randomUUID().toString())
                .setIssuedAt(iat)
                .setExpiration(exp)
                .signWith(key)
                .compact();

        cached = token;
        expMillis = exp.getTime();
        return token;
    }
}
