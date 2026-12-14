package expert.nbt.nutrimind.pages.game;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import expert.nbt.nutrimind.config.TestConfig;
import expert.nbt.nutrimind.i18n.Language;
import expert.nbt.nutrimind.i18n.UiText;
import expert.nbt.nutrimind.pages.BasePage;

/** Page shown at step two after choosing how to play. */
public final class ChooseGameModePage extends BasePage {
    public ChooseGameModePage(Page page, TestConfig routes) { super(page, routes); }

    public Locator heading() {
        return page().getByText(new UiText(Language.EN).text("app.stenTwo.txtTitle"),
                new Page.GetByTextOptions().setExact(true));
    }

    @Override protected void waitForPageContent() { heading().waitFor(); }
}
