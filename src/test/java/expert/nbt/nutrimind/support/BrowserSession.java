package expert.nbt.nutrimind.support;

import com.microsoft.playwright.*;
import expert.nbt.nutrimind.config.TestConfig;
import expert.nbt.nutrimind.reporting.ArtifactCollector;
import java.net.URI;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.setDefaultAssertionTimeout;

public final class BrowserSession implements AutoCloseable {
    private static final Logger log = LoggerFactory.getLogger(BrowserSession.class);
    private final TestConfig config;
    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private boolean tracing;
    private boolean sensitive;
    private final boolean restoreGoogleAuthentication;
    private final SecretRedactor redactor;
    private final CopyOnWriteArrayList<String> consoleLogs = new CopyOnWriteArrayList<>();
    private final CopyOnWriteArrayList<String> networkLogs = new CopyOnWriteArrayList<>();
    private static final int MAX_LOG_ENTRIES = 250;
    private static final int MAX_LOG_ENTRY_LENGTH = 2_000;
    private static final Pattern SENSITIVE_VALUE = Pattern.compile(
            "(?i)(access_token|refresh_token|authorization|password|token)\\s*[=:]\\s*[^\\s,}\\\"]+");

    public BrowserSession(TestConfig config, boolean restoreGoogleAuthentication) {
        this.config = config;
        this.restoreGoogleAuthentication = restoreGoogleAuthentication;
        this.redactor = new SecretRedactor(config.users());
    }
    public void start() {
        log.info("Starting Chromium (headless={})", config.headless());
        playwright = Playwright.create(new Playwright.CreateOptions().setEnv(Map.of("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1")));
        try { browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(config.headless())); }
        catch (RuntimeException e) { playwright.close(); playwright = null; throw e; }
        setDefaultAssertionTimeout(config.timeout());
    }
    // Ownership of this context and its pages remains with this session.
    @SuppressWarnings("resource")
    public Page newPage() {
        sensitive = restoreGoogleAuthentication;
        tracing = false;
        Browser.NewContextOptions options = new Browser.NewContextOptions().setLocale("uk-UA").setViewportSize(1440, 1000);
        if (restoreGoogleAuthentication) options.setStorageStatePath(config.googleStorageState());
        context = browser.newContext(options);
        context.setDefaultTimeout(config.timeout());
        context.setDefaultNavigationTimeout(30000);
        if (restoreGoogleAuthentication) restoreGoogleSessionStorage();
        else {
            context.tracing().start(new Tracing.StartOptions().setScreenshots(true).setSnapshots(true).setSources(true));
            tracing = true;
        }
        Page page = context.newPage();
        page.onConsoleMessage(message -> record(consoleLogs,
                "[" + message.type().toUpperCase() + "] " + message.text()));
        page.onPageError(error -> record(consoleLogs, "[PAGE ERROR] " + error));
        page.onRequest(request -> {
            if (isGameStart(request.url())) {
                record(networkLogs, "[REQUEST] " + request.method() + " " + safeUrl(request.url())
                        + " | body=" + request.postData());
            }
            if (isPlayerSave(request)) {
                record(networkLogs, "[PLAYER SAVE] " + request.method() + " " + safeUrl(request.url())
                        + " | body=" + request.postData());
            }
        });
        page.onRequestFailed(request -> record(networkLogs,
                "[REQUEST FAILED] " + request.method() + " " + safeUrl(request.url())
                        + " | " + request.failure()));
        page.onResponse(response -> {
            if (isGameStart(response.url()) || response.status() >= 400) {
                record(networkLogs, "[HTTP " + response.status() + "] "
                        + response.request().method() + " " + safeUrl(response.url()));
            }
            if (isGameStart(response.url()) && response.status() >= 400) {
                record(networkLogs, "[RESPONSE BODY] " + response.text());
            }
            if (response.status() >= 500 && response.request().method().equals("POST")
                    && URI.create(response.url()).getPath().endsWith("/user/login")) {
                log.warn("Authentication endpoint returned HTTP {}", response.status());
            }
        });
        return page;
    }
    private void record(CopyOnWriteArrayList<String> destination, String message) {
        if (destination.size() >= MAX_LOG_ENTRIES) return;
        String sanitized = SENSITIVE_VALUE.matcher(redactor.redact(message)).replaceAll("$1=[REDACTED]");
        destination.add(sanitized.length() > MAX_LOG_ENTRY_LENGTH
                ? sanitized.substring(0, MAX_LOG_ENTRY_LENGTH) + "…" : sanitized);
    }
    private String safeUrl(String url) {
        try {
            URI uri = URI.create(url);
            return new URI(uri.getScheme(), null, uri.getHost(), uri.getPort(), uri.getPath(), null, null).toString();
        } catch (Exception invalidUrl) {
            return "[unavailable URL]";
        }
    }
    private boolean isGameStart(String url) {
        try {
            return URI.create(url).getPath().endsWith("/game-start");
        } catch (IllegalArgumentException invalidUrl) {
            return false;
        }
    }
    private boolean isPlayerSave(Request request) {
        try {
            return request.method().equals("PUT")
                    && URI.create(request.url()).getPath().matches(".*/rooms/[^/]+/players/[^/]+$");
        } catch (IllegalArgumentException invalidUrl) {
            return false;
        }
    }
    private String consoleLog() { return String.join(System.lineSeparator(), consoleLogs); }
    private String networkLog() { return String.join(System.lineSeparator(), networkLogs); }
    private void restoreGoogleSessionStorage() {
        String sessionStorage = config.googleSessionStorage().replace("\\", "\\\\").replace("'", "\\'");
        context.addInitScript("(state => {"
                + "if (location.hostname.endsWith('nbt.expert')) {"
                + "for (const [key, value] of Object.entries(JSON.parse(state))) sessionStorage.setItem(key, value);"
                + "}})('" + sessionStorage + "')");
    }
    public void protect() {
        // Stop recording BEFORE either credential is passed to Playwright.
        sensitive = true;
        if (tracing) {
            tracing = false;
            try { context.tracing().stop(); }
            catch (RuntimeException e) { log.warn("Unable to stop private recording ({})", e.getClass().getSimpleName()); }
        }
    }
    public void finish(ArtifactCollector collector, String testId, boolean failed) {
        try { collector.finish(context, tracing, sensitive, testId, failed, consoleLog(), networkLog()); }
        finally {
            tracing = false;
            if (context != null) {
                try { context.close(); }
                catch (RuntimeException e) { log.warn("Context cleanup failed ({})", e.getClass().getSimpleName()); }
                finally { context = null; }
            }
        }
    }
    @Override public void close() {
        try {
            if (browser != null) browser.close();
        } catch (RuntimeException e) { log.warn("Browser cleanup failed ({})", e.getClass().getSimpleName()); }
        finally {
            if (playwright != null) {
                try { playwright.close(); }
                catch (RuntimeException e) { log.warn("Playwright cleanup failed ({})", e.getClass().getSimpleName()); }
            }
        }
    }
}
