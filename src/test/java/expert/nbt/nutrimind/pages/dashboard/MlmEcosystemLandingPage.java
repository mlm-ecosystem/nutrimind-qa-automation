package expert.nbt.nutrimind.pages.dashboard;

import expert.nbt.nutrimind.pages.BasePage;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import expert.nbt.nutrimind.config.TestConfig;
import java.util.regex.Pattern;

@SuppressWarnings("resource") // BrowserSession owns and closes all Playwright Page instances after each test.
public final class MlmEcosystemLandingPage extends BasePage {
    public MlmEcosystemLandingPage(Page page, TestConfig routes) {
        super(page, routes);
    }

    public String currentUrl() {
        return page().url();
    }

    public boolean isNutriMindLandingPage() {
        return Pattern.compile("^https://nutrimind\\.game\\.nbt\\.expert/(?:en/main\\.html)?(?:\\?.*)?$")
                .matcher(currentUrl()).matches();
    }

    public Locator documentBody() {
        return page().locator("body");
    }

    @Override
    protected void waitForPageContent() {
        page().locator("body").waitFor();
    }
}
