package expert.nbt.nutrimind.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;
import expert.nbt.nutrimind.config.TestConfig;
import java.util.regex.Pattern;

@SuppressWarnings("resource")
public final class EditingRoomPage extends BasePage {
    private final Runnable privacy;

    public EditingRoomPage(Page page, TestConfig routes, Runnable privacy) {
        super(page, routes);
        this.privacy = privacy;
    }

    public Locator playerName() {
        return page().getByRole(AriaRole.TEXTBOX,
                new Page.GetByRoleOptions().setName("Player name").setExact(true));
    }

    public Locator heading() {
        return page().getByText(Pattern.compile("^Editing a room$", Pattern.CASE_INSENSITIVE))
                .filter(new Locator.FilterOptions().setVisible(true));
    }

    public Locator playerNameField() {
        return playerName().locator("xpath=ancestor::mat-form-field");
    }

    public Locator saveButton() {
        return page().getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Save").setExact(true));
    }

    private Locator quest(String name) {
        // Quest cards are non-semantic div elements; locate the card by its visible title.
        return page().getByText(name, new Page.GetByTextOptions().setExact(true))
                .locator("xpath=ancestor::div[contains(@class, 'item-rq')]")
                .filter(new Locator.FilterOptions().setVisible(true));
    }

    private Locator selectedQuest(String name) {
        return quest(name).and(page().locator(".item-rq.selected"));
    }

    private Locator difficultyLevelOptions() {
        return page().locator("app-tmp-wt-player-info .gender-select").last()
                .locator(".item-gender")
                .filter(new Locator.FilterOptions().setVisible(true));
    }

    private Locator cancelButton() {
        return page().getByText(Pattern.compile("^Cancel$", Pattern.CASE_INSENSITIVE))
                .filter(new Locator.FilterOptions().setVisible(true));
    }

    public void clearPlayerName() {
        playerName().fill("");
        playerName().press("Tab");
    }

    public void enterPlayerName(String name) {
        playerName().fill("");
        playerName().pressSequentially(name, new Locator.PressSequentiallyOptions().setDelay(400));
        playerName().press("Tab");
    }

    public void selectQuest(String name) {
        waitUntilReady();
        if (!selectedQuest(name).isVisible()) {
            page().waitForResponse(response -> response.request().method().equals("GET")
                            && response.url().matches(".*/quests/\\d+$")
                            && response.status() == 200,
                    () -> quest(name).click());
        }
        page().waitForTimeout(1_000);
        waitUntilReady();
    }

    public void selectDifficultyLevelOne() {
        Locator levelOne = difficultyLevelOptions()
                .filter(new Locator.FilterOptions().setHasText(Pattern.compile("^(?:check\\s*)?1$")));
        levelOne.waitFor();
        Locator selectedLevelOne = levelOne.and(page().locator(".item-gender.selected"));
        if (!selectedLevelOne.isVisible()) {
            levelOne.click();
            page().waitForTimeout(1_000);
        }
        selectedLevelOne.waitFor();
    }

    public WaitingForPlayersPage saveEdits() {
        waitUntilReady();
        page().waitForCondition(() -> !playerName().inputValue().isBlank() && saveButton().isEnabled());
        saveButton().click();
        return new WaitingForPlayersPage(page(), routes(), privacy);
    }

    public void cancelGame() {
        cancelButton().locator("xpath=..").click();
    }

    public ChooseGameTypePage confirmCancellation() {
        button("Yes").click();
        return ready(new ChooseGameTypePage(page(), routes(), privacy));
    }

    @Override protected void waitForPageContent() {
        heading().waitFor();
        playerName().waitFor();
        cancelButton().waitFor();
        saveButton().waitFor();
        page().getByText("Creating room...", new Page.GetByTextOptions().setExact(true))
                .waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
    }
}
