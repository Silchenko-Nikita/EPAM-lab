package com.epam.security.bruteforce;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class LoginAttemptServiceTest {

    private final LoginAttemptService service = new LoginAttemptService();

    @AfterEach
    void tearDown() {
        getStore().clear();
    }

    @Test
    void initially_notLocked() {
        assertFalse(service.isLocked("alice"));
    }

    @Test
    void oneOrTwoFailures_doNotLock() {
        String u = "bob";
        service.onFailure(u);
        assertFalse(service.isLocked(u));

        service.onFailure(u);
        assertFalse(service.isLocked(u));
    }

    @Test
    void thirdFailure_locks() {
        String u = "carol";
        service.onFailure(u);
        service.onFailure(u);
        assertFalse(service.isLocked(u));

        service.onFailure(u);
        assertTrue(service.isLocked(u));
    }

    @Test
    void whileLocked_staysLocked_onFurtherFailures() {
        String u = "dave";
        service.onFailure(u);
        service.onFailure(u);
        service.onFailure(u);
        assertTrue(service.isLocked(u));

        service.onFailure(u);
        assertTrue(service.isLocked(u));
    }

    @Test
    void afterLockExpires_isUnlocked_andEntryRemoved() throws Exception {
        String u = "erin";

        service.onFailure(u);
        service.onFailure(u);
        service.onFailure(u);
        assertTrue(service.isLocked(u));

        Object entry = getEntry(u);
        setLong(entry, "lockUntilEpoch", Instant.now().getEpochSecond() - 1);

        assertFalse(service.isLocked(u));
        assertFalse(getStore().containsKey(u));
    }

    @Test
    void onSuccess_clearsAttemptsAndLock() {
        String u = "frank";
        service.onFailure(u);
        service.onFailure(u);
        service.onFailure(u);
        assertTrue(service.isLocked(u));

        service.onSuccess(u);
        assertFalse(service.isLocked(u));
        assertFalse(getStore().containsKey(u));
    }

    private Map<String, ?> getStore() {
        try {
            Field f = LoginAttemptService.class.getDeclaredField("store");
            f.setAccessible(true);
            return (Map<String, ?>) f.get(service);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private Object getEntry(String username) {
        var store = getStore();
        Object e = store.get(username);
        if (e == null) throw new IllegalStateException();
        return e;
    }

    private void setLong(Object target, String fieldName, long value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setLong(target, value);
    }
}
