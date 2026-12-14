package expert.nbt.nutrimind.contracts.config;

import expert.nbt.nutrimind.config.Credentials;
import expert.nbt.nutrimind.config.JsonObjectValidator;
import expert.nbt.nutrimind.config.TestConfig;
import expert.nbt.nutrimind.support.SecretRedactor;
import expert.nbt.nutrimind.support.AccountPool;
import java.util.List;
import java.util.Properties;
import java.nio.file.Files;
import java.nio.file.Path;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

/** Browser-free contracts for configuration data used by the smoke suite. */
public final class StepOneUtilityTest {
    private Properties defaults() {
        Properties values = new Properties();
        values.setProperty("baseUrl", "https://example.test/");
        values.setProperty("headless", "true");
        values.setProperty("timeout", "30000");
        return values;
    }

    @Test
    public void publicTestsCanLoadConfigWithoutAccounts() {
        TestConfig config = TestConfig.from(defaults());
        assertTrue(config.users().isEmpty());
        assertTrue(config.headless());
        assertEquals(config.timeout(), 30000.0);
        assertThrows(IllegalStateException.class, config::primary);

        Properties secondaryOnly = defaults();
        secondaryOnly.setProperty("user2.email", "secondary@example.test");
        secondaryOnly.setProperty("user2.password", "secondary-secret");
        TestConfig secondaryConfig = TestConfig.from(secondaryOnly);
        assertEquals(secondaryConfig.secondary().toString(), "secondary");
        assertThrows(IllegalStateException.class, secondaryConfig::primary);
    }

    @Test
    public void configuredAccountsMustBeCompleteAndDistinct() {
        Properties valid = defaults();
        valid.setProperty("username", " User@example.test ");
        valid.setProperty("password", "secret-one");
        valid.setProperty("user2.email", "second@example.test");
        valid.setProperty("user2.password", "secret-two");
        assertEquals(TestConfig.from(valid).users().size(), 2);

        Properties partial = defaults();
        partial.setProperty("username", "user@example.test");
        assertThrows(IllegalStateException.class, () -> TestConfig.from(partial));

        Properties partialSecondary = defaults();
        partialSecondary.setProperty("user2.email", "second@example.test");
        assertThrows(IllegalStateException.class, () -> TestConfig.from(partialSecondary));

        Properties duplicate = defaults();
        duplicate.setProperty("username", "User@example.test");
        duplicate.setProperty("password", "secret-one");
        duplicate.setProperty("user2.email", "user@EXAMPLE.test");
        duplicate.setProperty("user2.password", "secret-two");
        assertThrows(IllegalStateException.class, () -> TestConfig.from(duplicate));
    }

    @Test
    public void fourAccountsCanBeLeasedInPairsAndGoogleSecretsAreOnlyRedacted() {
        Properties properties = defaults();
        for (int slot = 1; slot <= 4; slot++) {
            String suffix = slot == 1 ? "" : String.valueOf(slot);
            properties.setProperty("TEST_EMAIL" + suffix, "account" + slot + "@example.test");
            properties.setProperty("TEST_PASSWORD" + suffix, "test-password-" + slot);
        }
        properties.setProperty("GOOGLE_EMAIL", "google@example.test");
        properties.setProperty("GOOGLE_PASSWORD", "google-secret");
        TestConfig config = TestConfig.from(properties);
        AccountPool pool = new AccountPool(config.users());
        List<Credentials> first = pool.acquire(2);
        List<Credentials> second = pool.acquire(2);
        assertTrue(java.util.Collections.disjoint(first, second));
        assertEquals(second.stream().map(Object::toString).toList(), List.of("tertiary", "quaternary"));
        pool.release(first);
        pool.release(second);
        assertEquals(pool.acquire(4), config.users());
        assertThrows(org.testng.SkipException.class, () -> pool.acquire(5));
        SecretRedactor redactor = new SecretRedactor(config.users(), config.redactionValues());
        for (String value : properties.stringPropertyNames()) {
            if (value.startsWith("TEST_") || value.startsWith("GOOGLE_"))
                assertFalse(redactor.redact(properties.getProperty(value)).contains(properties.getProperty(value)));
        }
        properties.setProperty("TEST_EMAIL4", "ACCOUNT3@example.test");
        assertThrows(IllegalStateException.class, () -> TestConfig.from(properties));
    }

    @Test
    public void headlessTimeoutAndOriginAreValidatedWithoutEchoingValues() {
        Properties invalidHeadless = defaults();
        invalidHeadless.setProperty("headless", "sometimes");
        assertThrows(IllegalArgumentException.class, () -> TestConfig.from(invalidHeadless));

        Properties invalidTimeout = defaults();
        invalidTimeout.setProperty("timeout", "Infinity");
        assertThrows(IllegalArgumentException.class, () -> TestConfig.from(invalidTimeout));

        Properties invalidOrigin = defaults();
        invalidOrigin.setProperty("baseUrl", "https://user:pass@example.test/");
        assertThrows(IllegalArgumentException.class, () -> TestConfig.from(invalidOrigin));
    }

    @Test
    public void googleStateJsonMustBeSyntacticallyValidAndSessionValuesMustBeStrings() {
        assertTrue(JsonObjectValidator.isObject("{\"cookies\":[],\"origins\":[]}"));
        assertFalse(JsonObjectValidator.isObject("{\"cookies\":[}"));
        assertFalse(JsonObjectValidator.isObject("{\"cookies\":[]} trailing"));
        assertTrue(JsonObjectValidator.isStringObject("{\"player\":\"{\\\"id\\\":\\\"safe\\\"}\"}"));
        assertFalse(JsonObjectValidator.isStringObject("{\"player\":42}"));
    }

    @Test
    public void googleStateDistinguishesMissingPartialMalformedAndExpiredState() throws Exception {
        Path directory = Files.createTempDirectory("google-state-contract-");
        Path storage = directory.resolve("storage.json");
        Path session = directory.resolve("session.json");
        Properties values = defaults();
        values.setProperty("google.storageState", storage.toString());
        values.setProperty("google.sessionStorage", session.toString());
        TestConfig config = TestConfig.from(values);

        assertFalse(config.hasGoogleAuthenticationState());
        Files.writeString(storage, "{\"cookies\":[],\"origins\":[]}");
        assertThrows(IllegalStateException.class, config::hasGoogleAuthenticationState);
        Files.writeString(session, "not-json");
        assertThrows(IllegalStateException.class, config::hasGoogleAuthenticationState);
        Files.writeString(session, "{\"player\":\"{\\\"expire_at\\\":1}\"}");
        assertThrows(IllegalStateException.class, config::hasGoogleAuthenticationState);
        Files.writeString(session, "{\"player\":\"{\\\"expire_at\\\":4102444800}\"}");
        assertTrue(config.hasGoogleAuthenticationState());

        Files.deleteIfExists(session);
        Files.deleteIfExists(storage);
        Files.deleteIfExists(directory);
    }

    @Test
    public void failureRedactionDoesNotExposeRoomCodeOrCredentials() {
        String username = "qa.user+private@example.test";
        String password = "private-pass-123";
        String roomCode = "room-code-987";
        SecretRedactor redactor = new SecretRedactor(
                List.of(new Credentials("primary", username, password)), List.of(roomCode));

        String encodedUsername = URLEncoder.encode(username, StandardCharsets.UTF_8);
        String sanitized = redactor.redact(username + " " + encodedUsername + " " + password + " " + roomCode);
        assertFalse(sanitized.contains(username));
        assertFalse(sanitized.contains(encodedUsername));
        assertFalse(sanitized.contains(password));
        assertFalse(sanitized.contains(roomCode));
        assertTrue(sanitized.contains("[REDACTED]"));

        IllegalStateException original = new IllegalStateException("primary failure contains " + password);
        original.addSuppressed(new RuntimeException("cleanup failure contains " + roomCode));
        Throwable safe = redactor.sanitize(original);
        assertFalse(safe.getMessage().contains(password));
        assertEquals(safe.getSuppressed().length, 1);
        assertFalse(safe.getSuppressed()[0].getMessage().contains(roomCode));
    }
}
