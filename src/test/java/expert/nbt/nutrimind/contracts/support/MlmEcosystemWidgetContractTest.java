package expert.nbt.nutrimind.contracts.support;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import expert.nbt.nutrimind.config.TestConfig;
import expert.nbt.nutrimind.i18n.Language;
import expert.nbt.nutrimind.pages.dashboard.MlmEcosystemWidget;
import java.net.URI;
import java.util.Map;
import java.util.Properties;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public final class MlmEcosystemWidgetContractTest {
    @Test
    public void waitsForAccountLinkAndRejectsStaleReferralId() {
        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions().setHeadless(true);
        String channel = System.getenv("DOM_TEST_CHROMIUM_CHANNEL");
        if (channel != null && !channel.isBlank()) options.setChannel(channel);
        Playwright.CreateOptions runtime = new Playwright.CreateOptions()
                .setEnv(Map.of("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1"));
        try (Playwright playwright = Playwright.create(runtime);
             Browser browser = playwright.chromium().launch(options);
             Page page = browser.newPage()) {
            page.setContent("""
                    <div class="fab-container"><div class="fab-options">
                      <a href="https://other.example.test/?ref_id=current">Other link</a>
                      <a id="mlm" href="https://example.test/?ref_id=old">MLM ecosystem</a>
                    </div></div>
                    """);
            MlmEcosystemWidget widget = new MlmEcosystemWidget(page, TestConfig.from(new Properties()), Language.EN);
            page.setDefaultTimeout(3000);
            page.evaluate("() => { setTimeout(() => document.querySelector('#mlm').href = 'https://example.test/?ref_id=current', 250); }");
            assertEquals(widget.externalLinkUri("current"), URI.create("https://example.test/?ref_id=current"));
            page.setDefaultTimeout(500);
            AssertionError failure = expectThrows(AssertionError.class, () -> widget.externalLinkUri("another"));
            assertTrue(failure.getMessage().contains("referral ID"));
        }
    }
}
