package expert.nbt.nutrimind.pages.game;

import expert.nbt.nutrimind.pages.BasePage;
import expert.nbt.nutrimind.components.DialogComponent;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import expert.nbt.nutrimind.config.TestConfig;

@SuppressWarnings("resource")
public final class GoalDescriptionModal extends BasePage {
    private final Runnable privacy;
    private final DialogComponent dialog;

    public GoalDescriptionModal(Page page, TestConfig routes, Runnable privacy) {
        super(page, routes);
        this.privacy = privacy;
        this.dialog = new DialogComponent(page, "Goal description");
    }

    private Locator dialog() {
        return dialog.root();
    }

    public Locator title() {
        return dialog.heading();
    }

    public Locator description() {
        // The description has no semantic role in the application.
        return dialog().locator(".block-descriptions");
    }

    public Locator gotItButton() {
        return dialog().getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Got it").setExact(true));
    }

    public Locator closeButton() {
        return dialog().getByRole(AriaRole.BUTTON).first();
    }

    public GameBoardPage close() {
        gotItButton().click();
        dialog.waitUntilClosed();
        return ready(new GameBoardPage(page(), routes(), privacy));
    }

    public WaitingForPlayersPage closeWithGotItToPreparingGame() {
        gotItButton().click();
        dialog.waitUntilClosed();
        return ready(new WaitingForPlayersPage(page(), routes(), privacy));
    }

    public GameBoardPage closeWithX() {
        closeButton().click();
        dialog.waitUntilClosed();
        return ready(new GameBoardPage(page(), routes(), privacy));
    }

    public WaitingForPlayersPage closeWithXToPreparingGame() {
        closeButton().click();
        dialog.waitUntilClosed();
        return ready(new WaitingForPlayersPage(page(), routes(), privacy));
    }

    @Override protected void waitForPageContent() {
        title().waitFor();
        gotItButton().waitFor();
    }
}
