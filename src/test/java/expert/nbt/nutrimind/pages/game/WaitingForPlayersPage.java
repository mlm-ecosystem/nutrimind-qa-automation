package expert.nbt.nutrimind.pages.game;

import expert.nbt.nutrimind.pages.BasePage;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import java.net.URI;
import com.microsoft.playwright.options.AriaRole;
import expert.nbt.nutrimind.config.TestConfig;
import expert.nbt.nutrimind.i18n.Language;
import expert.nbt.nutrimind.i18n.UiText;
import java.util.regex.Pattern;

@SuppressWarnings("resource")
public final class WaitingForPlayersPage extends BasePage {
    private final Runnable privacy;

    public WaitingForPlayersPage(Page page, TestConfig routes, Runnable privacy) {
        super(page, routes);
        this.privacy = privacy;
    }

    public EditingRoomPage openEditData() {
        editDataButton().first().locator("xpath=..").click();
        return ready(new EditingRoomPage(page(), routes(), privacy));
    }

    public Locator editDataButton() {
        return page().getByText(Pattern.compile("^Edit(?: data)?$", Pattern.CASE_INSENSITIVE))
                .filter(new Locator.FilterOptions().setVisible(true));
    }

    public Locator preparingDescription() {
        return page().getByText("Preparing for the game", new Page.GetByTextOptions().setExact(true));
    }

    public Locator roomName(String name) {
        return page().getByText(name, new Page.GetByTextOptions().setExact(true))
                .filter(new Locator.FilterOptions().setVisible(true));
    }

    public Locator roomOccupancy(int present, int capacity, Language language) {
        String label = new UiText(language).text("app.lobby.txtRoomNow");
        return page().getByText(label + ": " + present + "/" + capacity,
                        new Page.GetByTextOptions().setExact(true))
                .filter(new Locator.FilterOptions().setVisible(true));
    }

    public Locator goalDetailsLink() {
        return page().getByText("More", new Page.GetByTextOptions().setExact(true))
                .filter(new Locator.FilterOptions().setVisible(true));
    }

    public GoalDescriptionModal openGoalDescription() {
        goalDetailsLink().click();
        return ready(new GoalDescriptionModal(page(), routes(), privacy));
    }

    public ShareTheGameModal openShareTheGame() {
        page().getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Share the game").setExact(true)).click();
        return ready(new ShareTheGameModal(page(), routes(), privacy));
    }

    public Locator startTheGameButton() {
        return page().getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Start the game").setExact(true));
    }

    public GameBoardPage startTheGame() {
        waitUntilReady();
        preparingDescription().waitFor();
        startTheGameButton().waitFor();
        page().waitForCondition(() -> startTheGameButton().isEnabled());
        page().waitForTimeout(3_000);
        Response response = page().waitForResponse(
                candidate -> candidate.request().method().equals("POST")
                        && URI.create(candidate.url()).getPath().endsWith("/game-start"),
                () -> startTheGameButton().click());
        if (!response.ok()) throw new AssertionError("Start game failed: HTTP " + response.status() + " /game-start");
        return ready(new GameBoardPage(page(), routes(), privacy));
    }

    @Override protected void waitForPageContent() {
        editDataButton().waitFor();
    }
}
