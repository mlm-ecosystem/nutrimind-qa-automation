package expert.nbt.nutrimind.pages.game;

import expert.nbt.nutrimind.pages.BasePage;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;
import expert.nbt.nutrimind.config.TestConfig;
import expert.nbt.nutrimind.i18n.Language;
import expert.nbt.nutrimind.i18n.UiText;
import io.qameta.allure.Allure;
import java.net.URI;
import java.util.List;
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

    public Locator trainingMode(Language language) {
        return page().getByRole(AriaRole.CHECKBOX, new Page.GetByRoleOptions()
                .setName(new UiText(language).text("app.status.txtTrainingMode")).setExact(true));
    }

    public void disableTrainingMode(Language language) {
        trainingMode(language).uncheck();
    }

    public Locator newbieMode(Language language) {
        return page().getByRole(AriaRole.CHECKBOX, new Page.GetByRoleOptions()
                .setName(new UiText(language).text("app.status.txtNewbie")).setExact(true));
    }

    public void enableNewbieMode(Language language) {
        newbieMode(language).check();
    }

    public Locator mentorMode(Language language) {
        return page().getByRole(AriaRole.CHECKBOX, new Page.GetByRoleOptions()
                .setName(new UiText(language).text("app.stenOne.txtMentor")).setExact(true));
    }

    public void disableMentorMode(Language language) {
        mentorMode(language).uncheck();
    }

    public void hoverDifficultyInfo(Language language) {
        page().getByText(new UiText(language).text("app.playerForm.txtLevel"),
                        new Page.GetByTextOptions().setExact(true))
                .locator("..").locator("[appclickabletooltip]").hover();
    }

    public Locator difficultyTooltip(Language language) {
        return page().getByText(new UiText(language).text("app.playerForm.txtInfoLevel"),
                        new Page.GetByTextOptions().setExact(true))
                .filter(new Locator.FilterOptions().setVisible(true));
    }

    public Locator firstAvailableRole() {
        return roleCards().first();
    }

    @FunctionalInterface
    public interface RoleCheck {
        void verify(String role);
    }

    public void selectEachAvailableRole(RoleCheck... checks) {
        List<String> titles = roleCards().locator(".title-rq").allInnerTexts();
        if (titles.isEmpty()) throw new IllegalStateException("No role titles found in the room");
        Allure.step("Available roles: " + titles.size());
        for (String title : titles) {
            String role = title.strip();
            selectRole(role);
            for (RoleCheck check : checks) check.verify(role);
        }
    }

    private Locator roleCards() {
        return page().locator(".item-rq").filter(new Locator.FilterOptions().setVisible(true));
    }

    private Locator roleCard(String name) {
        Locator title = page().locator(".title-rq").and(
                page().getByText(name, new Page.GetByTextOptions().setExact(true)));
        return roleCards().filter(new Locator.FilterOptions().setHas(title));
    }

    private void selectRole(String name) {
        if (!selectedRole(name).isVisible()) roleCard(name).click();
    }

    public Locator selectedRole(String name) {
        return roleCard(name).and(page().locator(".item-rq.selected"));
    }

    public String roleGoal(String name) {
        return roleCard(name).locator(".description-rq").innerText().strip();
    }

    private Locator quest(String name) {
        // Quest cards are non-semantic div elements; locate the card by its visible title.
        return page().getByText(name, new Page.GetByTextOptions().setExact(true))
                .locator("xpath=ancestor::div[contains(@class, 'item-rq')]")
                .filter(new Locator.FilterOptions().setVisible(true));
    }

    public Locator selectedQuest(String name) {
        return quest(name).and(page().locator(".item-rq.selected"));
    }

    public Locator goal(Language language) {
        return page().getByText(new UiText(language).text("app.targets.txtTilte"),
                        new Page.GetByTextOptions().setExact(true))
                .locator("..").locator("..").locator(".description");
    }

    public Locator goalDescription(Language language) {
        return page().getByText(new UiText(language).text("app.targets.txtDescription"),
                        new Page.GetByTextOptions().setExact(true))
                .locator("..").locator("..").locator(".description");
    }

    public void ensureDifferentQuestSelected(String target, String alternative) {
        if (selectedQuest(target).isVisible()) selectQuest(alternative);
    }

    private Locator difficultyLevelOptions() {
        return page().locator("app-tmp-wt-player-info .gender-select").last()
                .locator(".item-gender")
                .filter(new Locator.FilterOptions().setVisible(true));
    }

    private Locator selectedPlayerGender() {
        return page().locator("app-tmp-wt-player-info .gender-select").first()
                .locator(".item-gender.selected");
    }

    public Locator playerGender(String name) {
        return page().locator("app-tmp-wt-player-info .gender-select").first()
                .locator(".item-gender")
                .filter(new Locator.FilterOptions().setHas(
                        page().getByText(name, new Page.GetByTextOptions().setExact(true))));
    }

    public Locator selectedPlayerGender(String name) {
        return playerGender(name).and(page().locator(".item-gender.selected"));
    }

    public void selectPlayerGender(String name) {
        playerGender(name).click();
    }

    private Locator selectedDifficultyLevel() {
        return page().locator("app-tmp-wt-player-info .gender-select").last()
                .locator(".item-gender.selected");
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
        playerName().waitFor();
        playerName().fill("");
        playerName().pressSequentially(name, new Locator.PressSequentiallyOptions().setDelay(200));
        playerName().press("Tab");
        page().waitForCondition(() -> name.equals(playerName().inputValue()));
    }

    public void selectQuest(String name) {
        waitUntilReady();
        if (!selectedQuest(name).isVisible()) {
            page().waitForResponse(response -> response.request().method().equals("GET")
                            && response.url().matches(".*/quests/\\d+$")
                            && response.status() == 200,
                    () -> quest(name).click());
        }
        selectedQuest(name).waitFor();
    }

    public void selectDifficultyLevelOne() {
        Locator levelOne = difficultyLevelOptions()
                .filter(new Locator.FilterOptions().setHasText(Pattern.compile("^(?:check\\s*)?1$")));
        levelOne.waitFor();
        Locator selectedLevelOne = levelOne.and(page().locator(".item-gender.selected"));
        if (!selectedLevelOne.isVisible()) {
            levelOne.click();
        }
        page().waitForTimeout(1_000);
        selectedLevelOne.waitFor();
    }

    public WaitingForPlayersPage saveEdits() {
        waitUntilReady();
        page().waitForCondition(() -> !playerName().inputValue().isBlank() && saveButton().isEnabled());
        Response response;
        try {
            response = page().waitForResponse(candidate ->
                            candidate.request().method().equals("PUT")
                                    && URI.create(candidate.url()).getPath()
                                    .matches(".*/rooms/[^/]+/players/[^/]+$"),
                    new Page.WaitForResponseOptions().setTimeout(15_000), saveButton()::click);
        } catch (TimeoutError timeout) {
            throw new AssertionError("Player save did not send a PUT /rooms/{room}/players/{player} request; "
                    + "the editing form may not have finished initializing", timeout);
        }
        if (!response.ok()) {
            throw new AssertionError("Player save failed: HTTP " + response.status());
        }
        return ready(new WaitingForPlayersPage(page(), routes(), privacy));
    }

    public void cancelGame() {
        cancelButton().locator("xpath=..").click();
    }

    public void cancelIfStillEditing() {
        if (page().isClosed()) return;
        waitForCleanupState();
        Locator shareDialog = page().getByRole(AriaRole.DIALOG)
                .filter(new Locator.FilterOptions().setHasText("Share the game"));
        if (shareDialog.isVisible()) {
            shareDialog.getByRole(AriaRole.BUTTON,
                    new Locator.GetByRoleOptions().setName("Close").setExact(true)).click();
            shareDialog.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
        }
        if (cancelButton().isVisible()) {
            cancelGame();
            button("Yes").waitFor();
            confirmCancellationAndWaitForGameSelection();
            return;
        }
        Locator editButton = page().getByText(Pattern.compile("^Edit(?: data)?$", Pattern.CASE_INSENSITIVE))
                .filter(new Locator.FilterOptions().setVisible(true));
        if (editButton.isVisible()) {
            editButton.first().locator("xpath=..").click();
            cancelButton().waitFor();
            cancelGame();
            button("Yes").waitFor();
            confirmCancellationAndWaitForGameSelection();
            return;
        }
        Locator exitButton = page().locator("app-exit-game").getByRole(AriaRole.BUTTON);
        if (exitButton.isVisible()) {
            exitButton.click();
            button("Yes").waitFor();
            confirmCancellationAndWaitForGameSelection();
            return;
        }
        throw new IllegalStateException("Created room is still open, but no supported cleanup action is available");
    }

    private void waitForCleanupState() {
        page().waitForLoadState();
        Locator editButton = page().getByText(Pattern.compile("^Edit(?: data)?$", Pattern.CASE_INSENSITIVE))
                .filter(new Locator.FilterOptions().setVisible(true)).first();
        Locator exitButton = page().locator("app-exit-game").getByRole(AriaRole.BUTTON).first();
        page().waitForCondition(() -> cancelButton().isVisible()
                || editButton.isVisible()
                || exitButton.isVisible());
    }

    public ChooseGameModePage confirmCancellation() {
        button("Yes").click();
        return ready(new ChooseGameModePage(page(), routes()));
    }

    private void confirmCancellationAndWaitForGameSelection() {
        button("Yes").click();
        Locator gameTypeHeading = new ChooseGameTypePage(page(), routes(), privacy).heading();
        Locator gameModeHeading = new ChooseGameModePage(page(), routes()).heading();
        page().waitForCondition(() -> gameTypeHeading.isVisible() || gameModeHeading.isVisible());
    }

    @Override protected void waitForPageContent() {
        heading().waitFor();
        playerName().waitFor();
        cancelButton().waitFor();
        saveButton().waitFor();
        page().getByText("Creating room...", new Page.GetByTextOptions().setExact(true))
                .waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
        selectedPlayerGender().waitFor();
        selectedDifficultyLevel().waitFor();
        page().locator(".item-rq.selected").first().waitFor();
        page().getByText("Goal", new Page.GetByTextOptions().setExact(true)).waitFor();
        page().getByText("Goal description", new Page.GetByTextOptions().setExact(true)).waitFor();
    }
}
