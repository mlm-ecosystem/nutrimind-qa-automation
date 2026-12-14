package expert.nbt.nutrimind.pages.referrals;

import expert.nbt.nutrimind.pages.BasePage;

import com.microsoft.playwright.Page;
import expert.nbt.nutrimind.config.TestConfig;
import expert.nbt.nutrimind.support.LinkContract;
import java.net.URI;

@SuppressWarnings("resource")
public final class ReferralLinkPage extends BasePage {
    public ReferralLinkPage(Page page, TestConfig routes) {
        super(page, routes);
    }

    public boolean hasReferralIdentifier(String expectedId) {
        if (LinkContract.hasReferralId(URI.create(page().url()), expectedId)) return true;
        return Boolean.TRUE.equals(page().evaluate("""
                expected => ['refid', 'refId'].some(key =>
                  sessionStorage.getItem(key) === expected || localStorage.getItem(key) === expected)
                """, expectedId));
    }

    public boolean isQuestionnairesPage() {
        return URI.create(page().url()).getPath().toLowerCase().contains("questionnaire");
    }

    public URI currentUri() {
        return URI.create(page().url());
    }

    @Override protected void waitForPageContent() {
        // The link can open either the login page or an authenticated game page.
    }
}
