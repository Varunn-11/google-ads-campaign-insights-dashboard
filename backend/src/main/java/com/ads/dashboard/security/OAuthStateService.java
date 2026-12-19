package com.ads.dashboard.security;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OAuthStateService {

    private static final long STATE_TTL_SECONDS = 600;
    private final SecureRandom secureRandom = new SecureRandom();
    private final Map<String, StateEntry> pendingStates = new ConcurrentHashMap<>();

    public String createState(Long userId, String customerId) {
        cleanupExpired();
        byte[] bytes = new byte[24];
        secureRandom.nextBytes(bytes);
        String state = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        pendingStates.put(state, new StateEntry(userId, customerId, Instant.now().plusSeconds(STATE_TTL_SECONDS)));
        return state;
    }

    public Optional<StateEntry> consumeState(String state) {
        if (state == null || state.isBlank()) {
            return Optional.empty();
        }
        StateEntry entry = pendingStates.remove(state);
        if (entry == null || entry.expiresAt().isBefore(Instant.now())) {
            return Optional.empty();
        }
        return Optional.of(entry);
    }

    private void cleanupExpired() {
        Instant now = Instant.now();
        pendingStates.entrySet().removeIf(e -> e.getValue().expiresAt().isBefore(now));
    }

    public record StateEntry(Long userId, String customerId, Instant expiresAt) {}
}
