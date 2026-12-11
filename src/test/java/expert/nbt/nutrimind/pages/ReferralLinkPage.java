package expert.nbt.nutrimind.pages;

import com.microsoft.playwright.Page;
import expert.nbt.nutrimind.config.TestConfig;
import java.net.URI;

@SuppressWarnings("resource")
public final class ReferralLinkPage extends BasePage {
    public ReferralLinkPage(Page page, TestConfig routes) {
        super(page, routes);
    }

    public boolean hasReferralIdentifier() {
        if (URI.create(page().url()).getQuery() != null && page().url().contains("refid=")) return true;
        return Boolean.TRUE.equals(page().evaluate("""
                () => ['refid', 'refId'].some(key => sessionStorage.getItem(key) || localStorage.getItem(key))
                """));
    }

    public boolean isQuestionnairesPage() {
        return URI.create(page().url()).getPath().toLowerCase().contains("questionnaire");
    }

    public String currentUrl() {
        return page().url();
    }

    @Override protected void waitForPageContent() {
        // The link can open either the login page or an authenticated game page.
    }
}
