package expert.nbt.nutrimind.pages.dashboard;

import expert.nbt.nutrimind.pages.BasePage;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Locator.WaitForOptions;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;
import expert.nbt.nutrimind.config.TestConfig;
import expert.nbt.nutrimind.i18n.Language;
import expert.nbt.nutrimind.i18n.UiText;
import expert.nbt.nutrimind.support.LinkContract;
import java.net.URI;

@SuppressWarnings("resource") // BrowserSession owns and closes all Playwright Page instances after each test.
public final class MlmEcosystemWidget extends BasePage {
    private final String linkName;

    public MlmEcosystemWidget(Page page, TestConfig routes, Language language) {
        super(page, routes);
        linkName = new UiText(language).text("app.footerReferal.txtMLMSystem");
    }

    public Locator information() {
        return page().locator(".fab-container .fab-options");
    }

    public Locator externalLink() {
        return information().getByRole(AriaRole.LINK,
                new Locator.GetByRoleOptions().setName(linkName).setExact(true));
    }

    public URI externalLinkUri(String expectedReferralId) {
        Locator link = externalLink();
        link.waitFor();
        try {
            page().waitForCondition(() -> {
                String href = link.getAttribute("href");
                return href != null && !href.isBlank()
                        && LinkContract.hasReferralId(LinkContract.requireHttpUrl(href), expectedReferralId);
            });
        } catch (TimeoutError timeout) {
            throw new AssertionError("The MLM ecosystem link did not load the current account's referral ID", timeout);
        }
        return LinkContract.requireHttpUrl(link.getAttribute("href"));
    }

    public Locator openButton() {
        return page().getByRole(AriaRole.BUTTON).filter(new Locator.FilterOptions()
                .setHas(page().getByText("handshake", new Page.GetByTextOptions().setExact(true))));
    }

    public Locator closeButton() {
        return page().getByRole(AriaRole.BUTTON).filter(new Locator.FilterOptions()
                .setHas(page().getByText("cancel", new Page.GetByTextOptions().setExact(true))));
    }

    public void open() {
        page().waitForLoadState();
        openButton().waitFor();
        page().waitForCondition(openButton()::isEnabled);
        openButton().click();
        waitUntilReady();
    }

    public void close() {
        closeButton().click();
        information().waitFor(new WaitForOptions().setState(WaitForSelectorState.HIDDEN));
    }

    public MlmEcosystemLandingPage openMlmEcosystem() {
        Page landing = page().waitForPopup(() -> externalLink().click());
        return ready(new MlmEcosystemLandingPage(landing, routes()));
    }

    @Override
    protected void waitForPageContent() {
        information().waitFor();
    }
}
