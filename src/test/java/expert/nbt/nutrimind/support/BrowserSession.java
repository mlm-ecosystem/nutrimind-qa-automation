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
    private static final ThreadLocal<BrowserSession> CURRENT = new ThreadLocal<>();
    private static final Logger log = LoggerFactory.getLogger(BrowserSession.class);
    private final TestConfig config;
    private record BrowserWorker(Playwright playwright, Browser browser) {
        void shutdown() {
            try { browser.close(); } finally { playwright.close(); }
        }
    }
    private static final ThreadLocal<BrowserWorker> WORKER = new ThreadLocal<>();
    private static final java.util.Set<BrowserWorker> workers = java.util.concurrent.ConcurrentHashMap.newKeySet();
    static { Runtime.getRuntime().addShutdownHook(new Thread(BrowserSession::closeWorkers)); }

    public static synchronized void closeWorkers() {
        for (BrowserWorker worker : workers) {
            try { worker.shutdown(); }
            catch (RuntimeException failure) { log.warn("Unable to close browser worker ({})", failure.getClass().getSimpleName()); }
            finally { workers.remove(worker); }
        }
    }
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

    public BrowserSession(TestConfig config, boolean restoreGoogleAuthentication, SecretRedactor redactor) {
        this.config = config;
        this.restoreGoogleAuthentication = restoreGoogleAuthentication;
        this.redactor = redactor;
    }
    public void start() {
        CURRENT.set(this);
        BrowserWorker worker = WORKER.get();
        if (worker == null || !workers.contains(worker) || !worker.browser().isConnected()) {
            if (worker != null && workers.remove(worker)) worker.playwright().close();
            Playwright playwright = Playwright.create(new Playwright.CreateOptions().setEnv(Map.of("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1")));
            try {
                Browser launched = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(config.headless()));
                worker = new BrowserWorker(playwright, launched);
                workers.add(worker);
                WORKER.set(worker);
            } catch (RuntimeException failure) {
                playwright.close();
                throw failure;
            }
        }
        browser = worker.browser();
        setDefaultAssertionTimeout(config.timeout());
    }
    // Ownership of this context and its pages remains with this session.
    @SuppressWarnings("resource")
    public Page newPage() {
        Browser.NewContextOptions options = new Browser.NewContextOptions().setLocale("uk-UA").setViewportSize(1440, 1000);
        if (restoreGoogleAuthentication) options.setStorageStatePath(config.googleStorageState());
        BrowserContext newContext = browser.newContext(options);
        initializeContext(newContext, restoreGoogleAuthentication);
        if (restoreGoogleAuthentication) restoreSessionStorage(newContext, config.googleSessionStorage());
        return createPage(newContext);
    }

    /** Creates an isolated context from a session held only in memory. */
    @SuppressWarnings("resource")
    public Page newPage(AuthSessionCache.CachedSession cachedSession) {
        Browser.NewContextOptions options = new Browser.NewContextOptions()
                .setLocale("uk-UA").setViewportSize(1440, 1000)
                .setStorageState(cachedSession.storageStateJson());
        BrowserContext newContext = browser.newContext(options);
        initializeContext(newContext, true);
        restoreSessionStorage(newContext, cachedSession.sessionStorageJson());
        return createPage(newContext);
    }

    private void initializeContext(BrowserContext newContext, boolean privateSession) {
        context = newContext;
        sensitive = privateSession;
        tracing = false;
        context.setDefaultTimeout(config.timeout());
        context.setDefaultNavigationTimeout(30000);
        if (privateSession) {
            protect();
        } else {
            context.tracing().start(new Tracing.StartOptions().setScreenshots(true).setSnapshots(true).setSources(true));
            tracing = true;
        }
    }

    private Page createPage(BrowserContext pageContext) {
        Page page = pageContext.newPage();
        observe(page);
        return page;
    }

    public AuthSessionCache.CachedSession snapshot(Page page) {
        BrowserContext pageContext = page.context();
        String sessionStorage = (String) page.evaluate("() => JSON.stringify(sessionStorage)");
        return new AuthSessionCache.CachedSession(pageContext.storageState(), sessionStorage);
    }
    public static void observeGuest(Page page) {
        BrowserSession session = CURRENT.get();
        if (session != null) session.observe(page);
    }
    private void observe(Page page) {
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
                try { record(networkLogs, "[RESPONSE BODY] " + response.text()); }
                catch (PlaywrightException unavailable) { record(networkLogs, "[RESPONSE BODY] unavailable"); }
            }
            if (response.status() >= 500 && response.request().method().equals("POST")
                    && URI.create(response.url()).getPath().endsWith("/user/login")) {
                log.warn("Authentication endpoint returned HTTP {}", response.status());
            }
        });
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
    private void restoreSessionStorage(BrowserContext target, String sessionStorageJson) {
        target.addInitScript("(state => {"
                + "if (location.hostname.endsWith('nbt.expert') && !sessionStorage.getItem('__nutrimind_state_restored')) {"
                + "for (const [key, value] of Object.entries(state)) {"
                + "if (sessionStorage.getItem(key) === null) sessionStorage.setItem(key, value);"
                + "}"
                + "sessionStorage.setItem('__nutrimind_state_restored', '1');"
                + "}})(" + sessionStorageJson + ")");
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
        collect(collector, testId, failed);
    }
    public void collect(ArtifactCollector collector, String testId, boolean failed) {
        if (context == null) return;
        collector.finish(context, tracing, sensitive, testId, failed, consoleLog(), networkLog());
        tracing = false;
        if (failed && browser != null) {
            int index = 0;
            for (BrowserContext other : browser.contexts()) {
                if (other != context) collector.finish(other, false, true, testId + "-guest-" + index++, true,
                        consoleLog(), networkLog());
            }
        }
    }
    @Override public void close() {
        try {
            if (browser != null && browser.isConnected()) {
                for (BrowserContext open : java.util.List.copyOf(browser.contexts())) open.close();
            }
        } catch (RuntimeException failure) {
            BrowserWorker worker = WORKER.get();
            WORKER.remove();
            if (worker != null && workers.remove(worker)) worker.shutdown();
            throw failure;
        } finally {
            context = null;
            CURRENT.remove();
        }
    }
}
