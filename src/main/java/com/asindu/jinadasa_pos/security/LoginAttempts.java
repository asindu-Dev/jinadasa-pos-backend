package com.asindu.jinadasa_pos.security;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Blocks a username for 5 minutes after 5 wrong passwords. Used by login and discount approval. */
@Component
@RequiredArgsConstructor
public class LoginAttempts {
    private static final int LIMIT = 5;
    private static final Duration BLOCK = Duration.ofMinutes(5);

    private record Failures(int count, Instant last) {
    }

    private final Clock clock;
    private final Map<String, Failures> failures = new ConcurrentHashMap<>();

    public boolean isBlocked(String username) {
        Failures f = failures.get(username);
        return f != null && f.count() >= LIMIT && !expired(f);
    }

    public void failed(String username) {
        failures.values().removeIf(this::expired);
        failures.merge(username, new Failures(1, clock.instant()),
                (old, one) -> new Failures(old.count() + 1, one.last()));
    }

    public void succeeded(String username) {
        failures.remove(username);
    }

    public void clear() {
        failures.clear();
    }

    private boolean expired(Failures f) {
        return f.last().plus(BLOCK).isBefore(clock.instant());
    }
}
