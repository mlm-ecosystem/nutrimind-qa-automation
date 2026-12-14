package expert.nbt.nutrimind.config;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.*;
import java.util.*;
import java.time.Instant;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TestConfig {
    private static final Pattern SESSION_EXPIRY = Pattern.compile("(?:\\\\)?\"expire_at(?:\\\\)?\"\\s*:\\s*\"?(\\d+)");
    private final URI game;
    private final boolean headless;
    private final double timeout;
    private final Credentials primaryUser;
    private final Credentials secondaryUser;
    private final List<Credentials> users;
    private final Path googleStorageState;
    private final Path googleSessionState;
    private final List<String> secrets;

    private TestConfig(Properties local) { this(local, true); }

    private TestConfig(Properties local, boolean useExternalValues) {
        game = base(value(local, "baseUrl", "BASE_URL", "https://play.nutrimind.game.nbt.expert/", useExternalValues));
        headless = booleanValue(value(local, "headless", "HEADLESS", "false", useExternalValues), "HEADLESS");
        timeout = positiveTimeout(value(local, "timeout", "TEST_TIMEOUT", "30000", useExternalValues));
        List<Credentials> configured = new ArrayList<>();
        String[] aliases = {"primary", "secondary", "tertiary", "quaternary"};
        Set<String> emails = new HashSet<>();
        Credentials[] slots = new Credentials[4];
        for (int i = 0; i < slots.length; i++) {
            String suffix = i == 0 ? "" : Integer.toString(i + 1);
            String prefix = "user" + (i + 1) + ".";
            String email = value(local, i == 0 ? "username" : prefix + "email", "TEST_EMAIL" + suffix, "", useExternalValues).trim();
            String password = value(local, i == 0 ? "password" : prefix + "password", "TEST_PASSWORD" + suffix, "", useExternalValues);
            validateCredentialPair(email, password, "TEST_EMAIL" + suffix + " and TEST_PASSWORD" + suffix);
            if (email.isBlank()) continue;
            if (!emails.add(email.toLowerCase(Locale.ROOT))) throw new IllegalStateException("Configured emails must identify different accounts");
            slots[i] = new Credentials(aliases[i], email, password);
            configured.add(slots[i]);
        }
        primaryUser = slots[0];
        secondaryUser = slots[1];
        users = List.copyOf(configured);
        List<String> privateValues = new ArrayList<>();
        for (String key : List.of("GOOGLE_EMAIL", "GOOGLE_PASSWORD")) {
            String localValue = local.getProperty(key, "");
            if (!localValue.isBlank()) privateValues.add(localValue);
            String external = useExternalValues ? System.getenv(key) : null;
            if (external != null && !external.isBlank()) privateValues.add(external);
        }
        secrets = List.copyOf(privateValues);
        googleStorageState = Path.of(value(local, "google.storageState", "GOOGLE_STORAGE_STATE_PATH",
                ".secrets/google-storage-state.json", useExternalValues));
        googleSessionState = Path.of(value(local, "google.sessionStorage", "GOOGLE_SESSION_STORAGE_PATH",
                ".secrets/google-session-storage.json", useExternalValues));
    }
    private static void validateCredentialPair(String username, String password, String names) {
        if (username.isBlank() != password.isBlank()) {
            throw new IllegalStateException("Configure both " + names + " or leave both empty");
        }
    }
    private static final class Holder { static final TestConfig INSTANCE = readConfig(); }
    public static TestConfig load() { return Holder.INSTANCE; }
    private static TestConfig readConfig() {
        Properties local = new Properties();
        Path file = Path.of(".secrets", "users.properties");
        if (Files.isRegularFile(file)) {
            try (InputStream input = Files.newInputStream(file)) { local.load(input); }
            catch (IOException e) { throw new IllegalStateException("Unable to load local credentials"); }
        }
        return new TestConfig(local);
    }
    public static TestConfig from(Properties values) { return new TestConfig(values, false); }

    private static String value(Properties local, String property, String env, String fallback, boolean useExternalValues) {
        if (!useExternalValues) {
            String value = local.getProperty(property);
            if (value == null) value = local.getProperty(env);
            return value == null || value.isBlank() ? fallback : value;
        }
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) value = System.getenv(env);
        if (value == null || value.isBlank()) value = local.getProperty(env, local.getProperty(property));
        return value == null || value.isBlank() ? fallback : value;
    }
    private static URI base(String value) {
        URI uri = URI.create(value.endsWith("/") ? value : value + "/");
        if (!Set.of("https", "http").contains(uri.getScheme()) || uri.getHost() == null
                || uri.getUserInfo() != null || uri.getQuery() != null || uri.getFragment() != null) {
            throw new IllegalArgumentException("Application URL must be HTTP(S)");
        }
        return uri;
    }
    private static boolean booleanValue(String value, String name) {
        if (value.equalsIgnoreCase("true")) return true;
        if (value.equalsIgnoreCase("false")) return false;
        throw new IllegalArgumentException(name + " must be true or false");
    }
    private static double positiveTimeout(String value) {
        try {
            double parsed = Double.parseDouble(value);
            if (Double.isFinite(parsed) && parsed > 0) return parsed;
        } catch (NumberFormatException ignored) {
            // Use a value-free error so configuration secrets and inputs never appear in diagnostics.
        }
        throw new IllegalArgumentException("TEST_TIMEOUT must be a finite positive number");
    }
    public String game(String path) { return game.resolve(path).toString(); }
    public boolean headless() { return headless; }
    public double timeout() { return timeout; }
    public Credentials primary() {
        if (primaryUser == null) throw new IllegalStateException("Configure TEST_EMAIL and TEST_PASSWORD for this test");
        return primaryUser;
    }
    public Credentials secondary() {
        if (secondaryUser == null) {
            throw new IllegalStateException("Configure TEST_EMAIL2 and TEST_PASSWORD2 for secondary-account scenarios");
        }
        return secondaryUser;
    }
    public List<Credentials> users() { return users; }
    public boolean hasGoogleAuthenticationState() {
        boolean hasStorageState = Files.isRegularFile(googleStorageState);
        boolean hasSessionState = Files.isRegularFile(googleSessionState);
        if (hasStorageState != hasSessionState) {
            throw new IllegalStateException("Configure both Google authentication state files or neither");
        }
        if (!hasStorageState) return false;
        try {
            String storageState = Files.readString(googleStorageState);
            String sessionStorage = Files.readString(googleSessionState);
            if (!JsonObjectValidator.isObject(storageState)) {
                throw new IllegalStateException("Google storage state must be a valid JSON object");
            }
            if (!JsonObjectValidator.isStringObject(sessionStorage)) {
                throw new IllegalStateException("Google session storage must be a valid JSON object of string values");
            }
            validateSessionExpiry(sessionStorage);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to validate Google authentication state");
        }
        return true;
    }
    private static void validateSessionExpiry(String sessionStorage) {
        Matcher expiry = SESSION_EXPIRY.matcher(sessionStorage);
        while (expiry.find()) {
            try {
                long timestamp = Long.parseLong(expiry.group(1));
                if (timestamp > 100_000_000_000L) timestamp /= 1_000;
                if (timestamp <= Instant.now().getEpochSecond()) {
                    throw new IllegalStateException("Google authentication session is expired; export the state again");
                }
            } catch (NumberFormatException invalidTimestamp) {
                throw new IllegalStateException("Google authentication session has an invalid expiry value");
            }
        }
    }
    public Path googleStorageState() { return googleStorageState; }
    public String googleSessionStorage() {
        if (!hasGoogleAuthenticationState()) throw new IllegalStateException("Google authentication state is unavailable");
        try {
            return Files.readString(googleSessionState);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load Google authentication state");
        }
    }
    public List<String> redactionValues() { return secrets; }
}
