package expert.nbt.nutrimind.pages.game;

import expert.nbt.nutrimind.pages.BasePage;
import expert.nbt.nutrimind.components.DialogComponent;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import expert.nbt.nutrimind.config.TestConfig;

@SuppressWarnings("resource")
public final class QuitGameModal extends BasePage {
    private final Runnable privacy;
    private final DialogComponent dialog;

    public QuitGameModal(Page page, TestConfig routes, Runnable privacy) {
        super(page, routes);
        this.privacy = privacy;
        this.dialog = new DialogComponent(page, "Quit Game");
    }

    private Locator dialog() {
        return dialog.root();
    }

    public Locator title() {
        return dialog.heading();
    }

    public Locator confirmation() {
        return dialog().getByText("Are you sure you want to quit the game?",
                new Locator.GetByTextOptions().setExact(true));
    }

    public Locator yesButton() {
        return dialog().getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Yes").setExact(true));
    }

    public Locator noButton() {
        return dialog().getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("No").setExact(true));
    }

    public GameBoardPage decline() {
        noButton().click();
        dialog.waitUntilClosed();
        return ready(new GameBoardPage(page(), routes(), privacy));
    }

    public ChooseGameTypePage confirm() {
        yesButton().click();
        dialog.waitUntilClosed();
        return ready(new ChooseGameTypePage(page(), routes(), privacy));
    }

    @Override protected void waitForPageContent() {
        title().waitFor();
        yesButton().waitFor();
        noButton().waitFor();
    }
}
