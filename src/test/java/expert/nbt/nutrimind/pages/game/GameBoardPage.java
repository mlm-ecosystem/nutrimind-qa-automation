package expert.nbt.nutrimind.pages.game;

import expert.nbt.nutrimind.pages.BasePage;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import expert.nbt.nutrimind.config.TestConfig;

@SuppressWarnings("resource")
public final class GameBoardPage extends BasePage {
    private static final double GAME_BOARD_READY_TIMEOUT = 60_000;
    private final Runnable privacy;

    public GameBoardPage(Page page, TestConfig routes, Runnable privacy) {
        super(page, routes);
        this.privacy = privacy;
    }

    public Locator waitingForTurn() {
        return page().getByText("Waiting for your turn", new Page.GetByTextOptions().setExact(true));
    }

    public Locator makeAMoveButton() {
        return page().getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Make a move").setExact(true));
    }

    public Locator goalDetailsLink() {
        return page().getByText("More", new Page.GetByTextOptions().setExact(true))
                .filter(new Locator.FilterOptions().setVisible(true));
    }

    public GoalDescriptionModal openGoalDescription() {
        goalDetailsLink().click();
        return ready(new GoalDescriptionModal(page(), routes(), privacy));
    }

    public Locator quitTheGameButton() {
        // The icon-only exit control has no accessible name; scope its role locator to the component.
        return page().locator("app-exit-game").getByRole(AriaRole.BUTTON);
    }

    public QuitGameModal openQuitGame() {
        quitTheGameButton().click();
        return ready(new QuitGameModal(page(), routes(), privacy));
    }

    @Override protected void waitForPageContent() {
        Locator.WaitForOptions ready = new Locator.WaitForOptions().setTimeout(GAME_BOARD_READY_TIMEOUT);
        waitingForTurn().waitFor(ready);
        makeAMoveButton().waitFor(ready);
    }
}
