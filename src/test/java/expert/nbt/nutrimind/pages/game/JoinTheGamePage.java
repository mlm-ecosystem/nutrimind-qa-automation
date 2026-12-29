package expert.nbt.nutrimind.pages.game;

import expert.nbt.nutrimind.pages.BasePage;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;
import expert.nbt.nutrimind.config.TestConfig;
import expert.nbt.nutrimind.i18n.Language;
import expert.nbt.nutrimind.i18n.UiText;
import java.util.regex.Pattern;

@SuppressWarnings("resource")
public final class JoinTheGamePage extends BasePage {
    private final Runnable privacy;
    private final Language language;
    private final UiText text;

    public JoinTheGamePage(Page page, TestConfig routes, Runnable privacy, Language language) {
        super(page, routes);
        this.privacy = privacy;
        this.language = language;
        this.text = new UiText(language);
    }

    public Locator heading() {
        return page().getByText(text.text("app.list.txtTilte"), new Page.GetByTextOptions().setExact(true));
    }

    public CreateNewGamePlayInTeamPage goBack() {
        page().getByText(text.text("app.buttons.txtBack"), new Page.GetByTextOptions().setExact(true))
                .filter(new Locator.FilterOptions().setVisible(true)).click();
        return ready(new CreateNewGamePlayInTeamPage(page(), routes(), privacy, language));
    }

    public Locator visibleGameCards() {
        return page().locator(".item-room").filter(new Locator.FilterOptions().setVisible(true));
    }

    public Locator firstVisibleGameCard() {
        return visibleGameCards().first();
    }

    public void scrollToEndOfGameList() {
        visibleGameCards().last().scrollIntoViewIfNeeded();
    }

    public void scrollToStartOfGameList() {
        firstVisibleGameCard().scrollIntoViewIfNeeded();
    }

    public String firstGameName() {
        String name = firstVisibleGameCard().locator(".block-name-game").innerText().strip();
        if (name.isBlank()) throw new AssertionError("The first game card has no name to search for");
        return name;
    }

    public Locator gameCardWithName(String name) {
        Locator title = page().locator(".block-name-game").and(
                page().getByText(name, new Page.GetByTextOptions().setExact(true)));
        return visibleGameCards().filter(new Locator.FilterOptions().setHas(title)).first();
    }

    public Locator gameSearchField() {
        return page().getByPlaceholder(text.text("app.list.txtFieldSearch"),
                new Page.GetByPlaceholderOptions().setExact(true));
    }

    public Locator resetSearchButton() {
        return button(text.text("app.buttons.txtCast"));
    }

    public void clearSearchWithCross() {
        page().locator("mat-form-field").filter(new Locator.FilterOptions().setHas(gameSearchField()))
                .locator(".mat-mdc-form-field-icon-suffix mat-icon").click();
    }

    public void clearSearchWithKeyboard() {
        Locator search = gameSearchField();
        search.press("ControlOrMeta+a");
        search.press("Backspace");
    }

    public void resetSearch() {
        resetSearchButton().click();
    }

    public void searchForGame(String name) {
        Locator search = gameSearchField();
        search.click();
        search.fill(name);
        // The first card already exists before the search. Wait for unrelated titles to disappear.
        visibleGameCards().locator(".block-name-game").filter(new Locator.FilterOptions().setHasNotText(name))
                .first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
    }

    public Locator noSearchResults() {
        return page().getByText(text.text("app.list.txtNotSearch"), new Page.GetByTextOptions().setExact(true));
    }

    private Locator protectedRoom(String exactName) {
        Locator room = page().locator(".item-room:has(input)")
                .filter(new Locator.FilterOptions().setHas(page().getByText(exactName,
                        new Page.GetByTextOptions().setExact(true))).setVisible(true));
        room.waitFor();
        room.getByPlaceholder("Enter password", new Locator.GetByPlaceholderOptions().setExact(true)).waitFor();
        return room;
    }

    private Locator securityCodeInput(String roomName) {
        return protectedRoom(roomName).getByPlaceholder("Enter password",
                new Locator.GetByPlaceholderOptions().setExact(true));
    }

    public Locator joinButton(String roomName) {
        return protectedRoom(roomName).getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName(Pattern.compile("^Join")));
    }

    private Locator startedGameCard() {
        Locator status = page().getByText(text.text("app.list.txtGameStarted"),
                new Page.GetByTextOptions().setExact(true)).filter(new Locator.FilterOptions().setVisible(true));
        return page().locator(".item-room").filter(new Locator.FilterOptions().setHas(status)).first();
    }

    public Locator startedGameStatus() {
        return startedGameCard().getByText(text.text("app.list.txtGameStarted"),
                new Locator.GetByTextOptions().setExact(true));
    }

    public Locator startedGameJoinButton() {
        return startedGameCard().locator("button.item-room-join");
    }

    public void attemptToJoinStartedGame() {
        // Send a pointer click without waiting for the disabled button to become enabled.
        startedGameJoinButton().click(new Locator.ClickOptions().setForce(true));
    }

    public void enterSecurityCode(String roomName, String code) {
        securityCodeInput(roomName).fill(code);
    }

    public EditingRoomPage joinRoom(String roomName) {
        joinButton(roomName).click();
        return ready(new EditingRoomPage(page(), routes(), privacy));
    }

    public Locator incorrectPasswordDialog() {
        return page().getByRole(AriaRole.DIALOG).filter(new Locator.FilterOptions()
                .setHasText("Incorrect room password."));
    }

    @Override protected void waitForPageContent() {
        heading().waitFor();
    }
}
