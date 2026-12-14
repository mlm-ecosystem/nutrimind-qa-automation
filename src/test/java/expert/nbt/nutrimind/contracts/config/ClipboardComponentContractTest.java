package expert.nbt.nutrimind.contracts.config;

import expert.nbt.nutrimind.components.ClipboardComponent;
import expert.nbt.nutrimind.config.TestConfig;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Route;
import java.util.Properties;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

/** Clipboard test uses a synthetic secure origin and isolated browser context only. */
@SuppressWarnings("resource")
public final class ClipboardComponentContractTest {
    @Test
    public void sentinelIsReplacedByTheRequestedCopyActionInTheIsolatedContext() {
        try (Playwright playwright = Playwright.create()) {
            BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions().setHeadless(true);
            String channel = System.getenv("DOM_TEST_CHROMIUM_CHANNEL");
            if (channel != null && !channel.isBlank()) launchOptions.setChannel(channel);
            try (Browser browser = playwright.chromium().launch(launchOptions);
                 BrowserContext context = browser.newContext();
                 Page page = context.newPage()) {
                page.route("https://example.test/**", route -> route.fulfill(
                        new Route.FulfillOptions().setContentType("text/html").setBody("""
                                <button id="copy" onclick="navigator.clipboard.writeText('copied-link')">Copy</button>
                                """)));
                page.navigate("https://example.test/clipboard");

                Properties values = new Properties();
                values.setProperty("baseUrl", "https://example.test/");
                values.setProperty("headless", "true");
                values.setProperty("timeout", "30000");
                String copiedValue = new ClipboardComponent(page, TestConfig.from(values))
                        .copyFrom(page.getByRole(com.microsoft.playwright.options.AriaRole.BUTTON,
                                new Page.GetByRoleOptions().setName("Copy").setExact(true)));

                assertEquals(copiedValue, "copied-link");
                assertEquals(page.evaluate("() => navigator.clipboard.readText()"), "copied-link");
            }
        }
    }
}
