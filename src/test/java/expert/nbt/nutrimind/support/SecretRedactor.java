package expert.nbt.nutrimind.support;

import expert.nbt.nutrimind.config.Credentials;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

public final class SecretRedactor {
    private final List<String> secrets;
    public SecretRedactor(List<Credentials> users) {
        this(users, List.of());
    }
    public SecretRedactor(List<Credentials> users, Collection<String> additionalSecrets) {
        Set<String> values = new HashSet<>();
        for (Credentials user : users) {
            for (String value : List.of(user.rawUsername(), user.rawPassword())) {
                values.add(value);
                values.add(URLEncoder.encode(value, StandardCharsets.UTF_8));
            }
        }
        for (String value : additionalSecrets) {
            if (value == null || value.isEmpty()) continue;
            values.add(value);
            values.add(URLEncoder.encode(value, StandardCharsets.UTF_8));
        }
        secrets = values.stream().filter(v -> !v.isEmpty()).sorted(Comparator.comparingInt(String::length).reversed()).toList();
    }
    public String redact(String text) {
        if (text == null) return null;
        for (String secret : secrets) text = text.replace(secret, "[REDACTED]");
        return text;
    }
    public Throwable sanitize(Throwable original) {
        return sanitize(original, Collections.newSetFromMap(new IdentityHashMap<>()));
    }
    private Throwable sanitize(Throwable original, Set<Throwable> visited) {
        if (original == null) return null;
        if (!visited.add(original)) return new RuntimeException("Additional failure details omitted");
        // Never retain the original cause/suppressed exceptions, which may contain locator values.
        String message = redact(original.getClass().getSimpleName() + ": " + original.getMessage());
        Throwable safe = original instanceof AssertionError ? new AssertionError(message)
                : original instanceof org.testng.SkipException ? new org.testng.SkipException(message)
                : new RuntimeException(message);
        safe.setStackTrace(original.getStackTrace());
        for (Throwable suppressed : original.getSuppressed()) safe.addSuppressed(sanitize(suppressed, visited));
        return safe;
    }
}
