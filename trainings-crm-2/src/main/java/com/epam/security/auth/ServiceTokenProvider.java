package com.epam.security.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
@RequiredArgsConstructor
public class ServiceTokenProvider {
    @Value("${security.jwt.secret}") private String secret;
    @Value("${security.jwt.issuer}") private String issuer;
    @Value("${security.jwt.audience}") private String audience;
    @Value("${security.jwt.ttl-seconds:300}") private long ttl;

    private volatile String cached;
    private volatile long expMillis;

    public synchronized String getToken() {
        long now = System.currentTimeMillis();
        if (cached != null && now < expMillis - 30_000) {
            return cached;
        }
        Date iat = new Date(now);
        Date exp = new Date(now + ttl * 1000);
        String token = io.jsonwebtoken.Jwts.builder()
                .setIssuer(issuer)
                .setAudience(audience)
                .setSubject("trainings-crm")
                .claim("scope", "internal")
                .setId(java.util.UUID.randomUUID().toString())
                .setIssuedAt(iat)
                .setExpiration(exp)
                .signWith(io.jsonwebtoken.security.Keys.hmacShaKeyFor(java.util.Base64.getDecoder().decode(secret)),
                        io.jsonwebtoken.SignatureAlgorithm.HS256)
                .compact();
        cached = token;
        expMillis = exp.getTime();
        return token;
    }
}
