package expert.nbt.nutrimind.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import expert.nbt.nutrimind.config.TestConfig;

@SuppressWarnings("resource") // BrowserSession owns and closes all Playwright Page instances after each test.
public final class MlmEcosystemLandingPage extends BasePage {
    public MlmEcosystemLandingPage(Page page, TestConfig routes) {
        super(page, routes);
    }

    public String currentUrl() {
        return page().url();
    }

    public Locator documentBody() {
        return page().locator("body");
    }

    @Override
    protected void waitForPageContent() {
        page().locator("body").waitFor();
    }
}
