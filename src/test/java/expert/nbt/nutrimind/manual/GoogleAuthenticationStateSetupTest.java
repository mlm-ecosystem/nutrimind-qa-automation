package expert.nbt.nutrimind.manual;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import expert.nbt.nutrimind.config.TestConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.regex.Pattern;

public final class GoogleAuthenticationStateSetupTest {
    private static final Path STATE_FILE = Path.of(".secrets", "google-storage-state.json");
    private static final Path SESSION_FILE = Path.of(".secrets", "google-session-storage.json");
    private static final Path PROFILE_DIR = Path.of(".secrets", "google-manual-profile");
    private static final int DEBUG_PORT = 9222;

    public static void main(String[] args) throws IOException {
        new GoogleAuthenticationStateSetupTest().saveGoogleAuthenticationState();
    }

    private void saveGoogleAuthenticationState() throws IOException {
        TestConfig config = TestConfig.load();
        Files.createDirectories(STATE_FILE.getParent());
        Files.createDirectories(PROFILE_DIR);
        Process chrome = launchExternalChrome(config.game(""));
        System.out.println("Complete Google sign-in in the opened Chrome window.");
        try (Playwright playwright = Playwright.create();
             com.microsoft.playwright.Browser browser = connectWhenReady(playwright)) {
            Page page = findGameTypePage(browser);
            if (page == null) throw new IllegalStateException("Google sign-in did not reach the game-type page within five minutes");
            BrowserContext context = page.context();
            context.storageState(new BrowserContext.StorageStateOptions().setPath(STATE_FILE).setIndexedDB(true));
            String sessionStorage = (String) page.evaluate("JSON.stringify(sessionStorage)");
            Files.writeString(SESSION_FILE, sessionStorage);
            System.out.println("Saved authenticated state in .secrets/. Do not commit or share these files.");
        } finally {
            chrome.destroy();
        }
    }

    private static com.microsoft.playwright.Browser connectWhenReady(Playwright playwright) {
        long deadline = System.nanoTime() + Duration.ofMinutes(5).toNanos();
        while (System.nanoTime() < deadline) {
            try {
                return playwright.chromium().connectOverCDP("http://127.0.0.1:" + DEBUG_PORT);
            } catch (RuntimeException notReady) {
                pause();
            }
        }
        throw new IllegalStateException("Chrome remote debugging was not available on port " + DEBUG_PORT);
    }

    private static Page findGameTypePage(com.microsoft.playwright.Browser browser) {
        Pattern gameTypeUrl = Pattern.compile("^https?://[^/?#]+/(?:[a-z]{2}/)?step-one(?:\\?.*)?$");
        Pattern gameTypeHeading = Pattern.compile("^(?:Choose a game (?:type|mode)|Оберіть тип гри)$",
                Pattern.CASE_INSENSITIVE);
        long deadline = System.nanoTime() + Duration.ofMinutes(5).toNanos();
        while (System.nanoTime() < deadline) {
            for (BrowserContext context : browser.contexts()) {
                for (Page page : context.pages()) {
                    if (gameTypeUrl.matcher(page.url()).matches() || isGameTypePage(page, gameTypeHeading)) return page;
                }
            }
            pause();
        }
        return null;
    }

    private static boolean isGameTypePage(Page page, Pattern heading) {
        try {
            return page.getByText(heading).first().isVisible();
        } catch (RuntimeException notReady) {
            return false;
        }
    }

    private static void pause() {
        try {
            Thread.sleep(1_000);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Google state setup was interrupted", interrupted);
        }
    }

    private static Process launchExternalChrome(String url) throws IOException {
        String executable = System.getProperty("google.chrome", chromeExecutable());
        return new ProcessBuilder(List.of(executable,
                "--remote-debugging-port=" + DEBUG_PORT,
                "--user-data-dir=" + PROFILE_DIR.toAbsolutePath(),
                "--no-first-run", "--no-default-browser-check", url)).inheritIO().start();
    }

    private static String chromeExecutable() {
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("mac")) return "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome";
        if (os.contains("win")) return "C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe";
        return "google-chrome";
    }
}
