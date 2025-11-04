package com.epam.security.auth;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RevokedTokenService {
    private final Map<String, Long> revoked = new ConcurrentHashMap<>();

    public void revoke(String jti, long expMillis) {
        revoked.put(jti, expMillis);
    }

    public boolean isRevoked(String jti) {
        Long exp = revoked.get(jti);
        if (exp == null) { return false; }
        if (exp < System.currentTimeMillis()) { revoked.remove(jti); return false; }
        return true;
    }

    @Scheduled(fixedDelayString = "${security.revoked.cleanup-ms:60000}")
    public void purgeExpired() {
        long now = System.currentTimeMillis();
        revoked.entrySet().removeIf(e -> e.getValue() <= now);
    }
}
