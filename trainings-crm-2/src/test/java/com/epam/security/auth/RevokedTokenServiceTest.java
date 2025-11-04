package com.epam.security.auth;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RevokedTokenServiceTest {

    private final RevokedTokenService service = new RevokedTokenService();

    @AfterEach
    void tearDown() {
        getStore().clear();
    }

    @Test
    void isRevoked_returnsFalse_whenNotPresent() {
        assertFalse(service.isRevoked("nope"));
    }

    @Test
    void revoke_thenIsRevokedTrue_untilExpired_thenFalseAndRemoved() throws Exception {
        String jti = "jti-123";
        long now = System.currentTimeMillis();

        service.revoke(jti, now + 1_000);

        assertTrue(service.isRevoked(jti));

        getStore().put(jti, now - 1);

        assertFalse(service.isRevoked(jti));
        assertFalse(getStore().containsKey(jti));
    }

    @Test
    void purgeExpired_removesOnlyExpiredEntries() {
        long now = System.currentTimeMillis();
        String expired1 = "e1";
        String expired2 = "e2";
        String valid = "v1";

        getStore().put(expired1, now - 10);
        getStore().put(expired2, now);
        getStore().put(valid,    now + 60_000);

        service.purgeExpired();

        assertFalse(getStore().containsKey(expired1));
        assertFalse(getStore().containsKey(expired2));
        assertTrue(getStore().containsKey(valid));
    }

    private Map<String, Long> getStore() {
        try {
            Field f = RevokedTokenService.class.getDeclaredField("revoked");
            f.setAccessible(true);
            return (Map<String, Long>) f.get(service);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
