package expert.nbt.nutrimind.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import expert.nbt.nutrimind.config.TestConfig;

@SuppressWarnings("resource")
public final class QuitGameModal extends BasePage {
    private final Runnable privacy;

    public QuitGameModal(Page page, TestConfig routes, Runnable privacy) {
        super(page, routes);
        this.privacy = privacy;
    }

    private Locator dialog() {
        return page().getByRole(AriaRole.DIALOG).filter(new Locator.FilterOptions().setHasText("Quit Game"));
    }

    public Locator title() {
        return dialog().getByText("Quit Game", new Locator.GetByTextOptions().setExact(true));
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
        return ready(new GameBoardPage(page(), routes(), privacy));
    }

    public ChooseGameTypePage confirm() {
        yesButton().click();
        return ready(new ChooseGameTypePage(page(), routes(), privacy));
    }

    @Override protected void waitForPageContent() {
        title().waitFor();
        yesButton().waitFor();
        noButton().waitFor();
    }
}
