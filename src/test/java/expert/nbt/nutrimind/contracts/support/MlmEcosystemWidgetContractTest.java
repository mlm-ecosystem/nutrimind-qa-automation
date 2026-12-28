package expert.nbt.nutrimind.contracts.support;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Route;
import expert.nbt.nutrimind.config.TestConfig;
import expert.nbt.nutrimind.i18n.Language;
import expert.nbt.nutrimind.pages.dashboard.MlmEcosystemWidget;
import java.util.Map;
import java.util.Properties;
import org.testng.annotations.Test;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public final class MlmEcosystemWidgetContractTest {
    @Test
    public void opensWidgetWithoutReferralParameterOnGamePage() {
        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions().setHeadless(true);
        String channel = System.getenv("DOM_TEST_CHROMIUM_CHANNEL");
        if (channel != null && !channel.isBlank()) options.setChannel(channel);
        Playwright.CreateOptions runtime = new Playwright.CreateOptions()
                .setEnv(Map.of("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1"));
        try (Playwright playwright = Playwright.create(runtime);
             Browser browser = playwright.chromium().launch(options);
             Page page = browser.newPage()) {
            page.route("https://game.example.test/step-one", route -> route.fulfill(
                    new Route.FulfillOptions().setContentType("text/html").setBody("""
                            <button onclick="document.querySelector('.fab-options').hidden = false">handshake</button>
                            <div class="fab-container"><div class="fab-options" hidden>
                              <a href="https://other.example.test/">Other link</a>
                              Register in the <a href="https://example.test/?ref_id=current">MLM ecosystem</a>
                              and build your structure
                              <button>cancel</button>
                            </div></div>
                            """)));
            page.navigate("https://game.example.test/step-one");
            MlmEcosystemWidget widget = new MlmEcosystemWidget(page, TestConfig.from(new Properties()), Language.EN);
            widget.open();
            assertThat(widget.externalLink()).hasAttribute("href", "https://example.test/?ref_id=current");
            assertThat(widget.closeButton()).isVisible();
        }
    }
}
