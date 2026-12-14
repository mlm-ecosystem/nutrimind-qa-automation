package expert.nbt.nutrimind.support;

import java.util.concurrent.ConcurrentHashMap;

/** Keeps authenticated browser state in memory for the lifetime of the test suite. */
public final class AuthSessionCache {
    private static final ConcurrentHashMap<String, CachedSession> SESSIONS = new ConcurrentHashMap<>();

    private AuthSessionCache() { }

    public static CachedSession get(String username) { return SESSIONS.get(username); }

    public static void put(String username, CachedSession session) {
        if (username == null || username.isBlank()) throw new IllegalArgumentException("Session username is required");
        SESSIONS.put(username, session);
    }

    public static void invalidate(String username) {
        if (username != null) SESSIONS.remove(username);
    }

    public static void clearAll() { SESSIONS.clear(); }

    public record CachedSession(String storageStateJson, String sessionStorageJson) {
        public CachedSession {
            if (storageStateJson == null || sessionStorageJson == null) {
                throw new IllegalArgumentException("Both in-memory session states are required");
            }
        }

        @Override public String toString() { return "CachedSession[redacted]"; }
    }
}
