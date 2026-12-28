package expert.nbt.nutrimind.pages.dashboard;

import expert.nbt.nutrimind.pages.BasePage;
import expert.nbt.nutrimind.pages.game.ChooseGameTypePage;
import expert.nbt.nutrimind.components.DialogComponent;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import expert.nbt.nutrimind.config.TestConfig;
import expert.nbt.nutrimind.i18n.Language;
import expert.nbt.nutrimind.i18n.UiText;
import java.util.regex.Pattern;

@SuppressWarnings("resource")
public final class ProgressModal extends BasePage {
    private final Runnable privacy;
    private final DialogComponent dialog;

    public ProgressModal(Page page, TestConfig routes, Runnable privacy, Language language) {
        super(page, routes);
        this.privacy = privacy;
        this.dialog = new DialogComponent(page, new UiText(language).text("app.progressWindow.txtTitle"));
    }

    private Locator dialog() {
        return dialog.root();
    }

    public Locator title() {
        return dialog.heading();
    }

    public Locator idColumn() {
        return dialog().getByText("ID", new Locator.GetByTextOptions().setExact(true));
    }

    public Locator nameColumn() {
        return dialog().getByText("Name", new Locator.GetByTextOptions().setExact(true));
    }

    public Locator continueButton() {
        return dialog().getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName(Pattern.compile("continue", Pattern.CASE_INSENSITIVE)));
    }

    public ChooseGameTypePage continueToGameTypes() {
        continueButton().click();
        dialog.waitUntilClosed();
        return ready(new ChooseGameTypePage(page(), routes(), privacy));
    }

    @Override protected void waitForPageContent() {
        title().waitFor();
        continueButton().waitFor();
    }
}
