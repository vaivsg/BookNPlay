package com.booknplay.booking.service;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class BookingLockManager {

    private final ConcurrentHashMap<String, Instant> locks = new ConcurrentHashMap<>();

    public boolean tryLock(String key, Duration ttl) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(ttl);
        AtomicBoolean acquired = new AtomicBoolean(false);

        locks.compute(key, (k, existing) -> {
            if (existing == null || existing.isBefore(now)) {
                acquired.set(true);
                return expiresAt;
            }
            return existing;
        });

        return acquired.get();
    }

    public void release(String key) {
        locks.remove(key);
    }
}

