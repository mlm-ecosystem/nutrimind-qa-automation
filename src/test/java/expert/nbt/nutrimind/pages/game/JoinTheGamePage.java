package expert.nbt.nutrimind.pages.game;

import expert.nbt.nutrimind.pages.BasePage;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import expert.nbt.nutrimind.config.TestConfig;
import expert.nbt.nutrimind.i18n.Language;
import expert.nbt.nutrimind.i18n.UiText;
import java.util.regex.Pattern;

@SuppressWarnings("resource")
public final class JoinTheGamePage extends BasePage {
    private final Runnable privacy;
    private final UiText text;

    public JoinTheGamePage(Page page, TestConfig routes, Runnable privacy, Language language) {
        super(page, routes);
        this.privacy = privacy;
        this.text = new UiText(language);
    }

    public Locator visibleGameCards() {
        return page().locator(".item-room").filter(new Locator.FilterOptions().setVisible(true));
    }

    public Locator firstVisibleGameCard() {
        return visibleGameCards().first();
    }

    public void searchForGame(String name) {
        Locator search = page().getByPlaceholder(text.text("app.list.txtFieldSearch"),
                new Page.GetByPlaceholderOptions().setExact(true));
        search.click();
        search.fill(name);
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
        page().getByText(text.text("app.list.txtTilte"), new Page.GetByTextOptions().setExact(true)).waitFor();
    }
}
