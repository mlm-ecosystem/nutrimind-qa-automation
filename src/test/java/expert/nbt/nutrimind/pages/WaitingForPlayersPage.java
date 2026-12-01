package expert.nbt.nutrimind.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import expert.nbt.nutrimind.config.TestConfig;
import java.net.URI;
import java.util.regex.Pattern;

@SuppressWarnings("resource")
public final class WaitingForPlayersPage extends BasePage {
    private final Runnable privacy;

    public WaitingForPlayersPage(Page page, TestConfig routes, Runnable privacy) {
        super(page, routes);
        this.privacy = privacy;
    }

    public EditingRoomPage openEditData() {
        editDataButton().locator("xpath=..")
                .evaluate("element => element.click()");
        return ready(new EditingRoomPage(page(), routes(), privacy));
    }

    public Locator editDataButton() {
        return page().getByText(Pattern.compile("^Edit(?: data)?$", Pattern.CASE_INSENSITIVE))
                .filter(new Locator.FilterOptions().setVisible(true));
    }

    public Locator preparingDescription() {
        return page().getByText("Preparing for the game", new Page.GetByTextOptions().setExact(true));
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

    public String roomUuid() {
        return URI.create(page().url()).getPath().replaceFirst(".*/", "");
    }

    public GameBoardPage startTheGame() {
        waitUntilReady();
        preparingDescription().waitFor();
        startTheGameButton().waitFor();
        page().waitForCondition(() -> startTheGameButton().isEnabled());
        page().waitForTimeout(1_000);
        startTheGameButton().click();
        return ready(new GameBoardPage(page(), routes(), privacy));
    }

    @Override protected void waitForPageContent() {
        editDataButton().waitFor();
    }
}
