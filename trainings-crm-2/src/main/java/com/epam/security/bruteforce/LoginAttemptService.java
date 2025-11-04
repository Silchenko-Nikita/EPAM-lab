package com.epam.security.bruteforce;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {
    private static final int MAX_ATTEMPTS = 3;
    private static final long LOCK_SECONDS = 5 * 60;

    private static class Entry {
        int attempts;
        long lockUntilEpoch;
    }

    private final Map<String, Entry> store = new ConcurrentHashMap<>();

    public boolean isLocked(String username) {
        Entry e = store.get(username);
        if (e == null) { return false; }
        long now = Instant.now().getEpochSecond();
        if (e.lockUntilEpoch > now) { return true; }
        if (e.lockUntilEpoch != 0) {
            store.remove(username);
        }
        return false;
    }

    public void onSuccess(String username) {
        store.remove(username);
    }

    public void onFailure(String username) {
        Entry e = store.computeIfAbsent(username, k -> new Entry());
        e.attempts++;
        if (e.attempts >= MAX_ATTEMPTS) {
            e.lockUntilEpoch = Instant.now().getEpochSecond() + LOCK_SECONDS;
        }
    }
}
