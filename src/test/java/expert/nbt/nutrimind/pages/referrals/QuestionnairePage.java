package expert.nbt.nutrimind.pages.referrals;

import expert.nbt.nutrimind.pages.BasePage;

import com.microsoft.playwright.Page;
import expert.nbt.nutrimind.config.TestConfig;
import java.net.URI;

@SuppressWarnings("resource")
public final class QuestionnairePage extends BasePage {
    public QuestionnairePage(Page page, TestConfig routes) {
        super(page, routes);
    }

    public String title() {
        return page().title();
    }

    public URI currentUri() { return URI.create(page().url()); }

    @Override protected void waitForPageContent() {
        // The questionnaire is an external page without a shared stable element.
    }
}
