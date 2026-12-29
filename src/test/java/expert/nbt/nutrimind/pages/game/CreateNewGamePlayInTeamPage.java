package expert.nbt.nutrimind.pages.game;

import expert.nbt.nutrimind.pages.BasePage;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.AriaRole;
import expert.nbt.nutrimind.config.TestConfig;
import expert.nbt.nutrimind.i18n.Language;
import expert.nbt.nutrimind.i18n.UiText;
import expert.nbt.nutrimind.support.RoomCleanup;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;

@SuppressWarnings("resource")
public final class CreateNewGamePlayInTeamPage extends BasePage {
    private static final int MAX_GAME_NAME_LENGTH = 90;
    private static final DateTimeFormatter ROOM_NAME_TIME = DateTimeFormatter.ofPattern("yyyyMMdd HHmmssSSS");
    private final Runnable privacy;
    private final Language language;
    private final UiText text;

    public CreateNewGamePlayInTeamPage(Page page, TestConfig routes, Runnable privacy, Language language) {
        super(page, routes);
        this.privacy = privacy;
        this.language = language;
        this.text = new UiText(language);
    }

    public Locator gameModeHeading() {
        return page().getByText(text.text("app.stenTwo.txtTitle"), new Page.GetByTextOptions().setExact(true));
    }

    public Locator organizerOption() {
        return page().getByText(text.text("app.stenTwo.txtOnOnesOwn"), new Page.GetByTextOptions().setExact(true))
                .filter(new Locator.FilterOptions().setVisible(true));
    }

    public Locator guestOption() {
        return page().getByText(text.text("app.stenTwo.txtTeams"), new Page.GetByTextOptions().setExact(true))
                .filter(new Locator.FilterOptions().setVisible(true));
    }

    public CreateNewGamePlayInTeamPage selectOrganizer() {
        organizerOption().locator("xpath=..").click();
        page().getByText(Pattern.compile("^Game creation$", Pattern.CASE_INSENSITIVE)).waitFor();
        gameName().waitFor();
        createButton().waitFor();
        return this;
    }

    public JoinTheGamePage selectGuest() {
        guestOption().locator("xpath=..").click();
        return ready(new JoinTheGamePage(page(), routes(), privacy, language));
    }

    public void waitForRoleSelection() {
        organizerOption().waitFor();
        guestOption().waitFor();
    }

    public Locator backButton() { return page().getByText(text.text("app.buttons.txtBack"), new Page.GetByTextOptions().setExact(true))
                .filter(new Locator.FilterOptions().setVisible(true)); }

    public ChooseGameTypePage goBack() {
        backButton().click();
        return ready(new ChooseGameTypePage(page(), routes(), privacy, language));
    }

    public Locator gameName() {
        return page().getByRole(com.microsoft.playwright.options.AriaRole.TEXTBOX,
                new Page.GetByRoleOptions().setName("Enter game name").setExact(true));
    }

    public void enterGameName(String name) {
        gameName().fill(name);
    }

    public void enterGameNameLongerThanLimit() {
        enterGameName("A".repeat(MAX_GAME_NAME_LENGTH + 1));
    }

    public String enterUniqueSmoke97GameName() {
        return enterUniqueGameName("Кейс 97");
    }

    public String enterUniqueGameName(String prefix) {
        String name = prefix + " " + LocalDateTime.now().format(ROOM_NAME_TIME);
        enterGameName(name);
        return name;
    }

    public Locator securityCode() {
        return page().getByRole(com.microsoft.playwright.options.AriaRole.TEXTBOX,
                new Page.GetByRoleOptions().setName("Enter the room password").setExact(true));
    }

    public void enterSecurityCode(String code) {
        securityCode().fill(code);
    }

    public void selectNumberOfPlayers(int count) {
        numberOfPlayersOption(count).click(new Locator.ClickOptions().setForce(true));
        selectedNumberOfPlayers(count).waitFor();
    }

    public Locator selectedNumberOfPlayers(int count) {
        return page().locator(".item-count.selected")
                .filter(new Locator.FilterOptions().setHasText(playerCountPattern(count)));
    }

    private Locator numberOfPlayersOption(int count) {
        return page().locator(".item-count")
                .filter(new Locator.FilterOptions().setHasText(playerCountPattern(count)))
                .filter(new Locator.FilterOptions().setVisible(true));
    }

    private static Pattern playerCountPattern(int count) {
        return Pattern.compile("^\\s*" + count + "\\s*$");
    }

    public Locator createButton() {
        return page().getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Create").setExact(true));
    }

    public Locator creationError() {
        return page().locator("mat-error, [role='alert'], mat-snack-bar-container, .mat-mdc-snack-bar-container")
                .filter(new Locator.FilterOptions().setVisible(true)).first();
    }

    public void submitCreate() {
        createButton().click();
    }

    public EditingRoomPage createGame() {
        EditingRoomPage room = new EditingRoomPage(page(), routes(), privacy);
        RoomCleanup.RoomRegistration registration = RoomCleanup.prepareRoomCreation(page(), room::cancelIfStillEditing);
        createRoom(createButton());
        page().waitForCondition(() -> !page().url().contains("/create-game;view=many-players"));
        registration.created();
        room.waitUntilReady();
        return room;
    }

    @Override protected void waitForPageContent() {
        waitForRoleSelection();
    }
}
