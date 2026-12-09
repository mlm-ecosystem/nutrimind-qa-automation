package expert.nbt.nutrimind.pages;

import com.microsoft.playwright.Page;
import expert.nbt.nutrimind.config.TestConfig;

@SuppressWarnings("resource")
public final class QuestionnairePage extends BasePage {
    public QuestionnairePage(Page page, TestConfig routes) {
        super(page, routes);
    }

    public String title() {
        return page().title();
    }

    @Override protected void waitForPageContent() {
        // The questionnaire is an external page without a shared stable element.
    }
}
