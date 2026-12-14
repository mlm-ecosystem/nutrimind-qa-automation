package expert.nbt.nutrimind.pages.game;

import expert.nbt.nutrimind.pages.BasePage;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import expert.nbt.nutrimind.config.TestConfig;
import expert.nbt.nutrimind.i18n.Language;
import expert.nbt.nutrimind.i18n.UiText;
import expert.nbt.nutrimind.support.RoomCleanup;
import java.util.regex.Pattern;

@SuppressWarnings("resource")
public final class CreateNewGameSoloPage extends BasePage {
    private final Runnable privacy;
    private final Language language;
    private final UiText text;

    public CreateNewGameSoloPage(Page page, TestConfig routes, Runnable privacy, Language language) {
        super(page, routes);
        this.privacy = privacy;
        this.language = language;
        this.text = new UiText(language);
    }
    private Locator gameType(String type) {
        return page().getByText(Pattern.compile("^" + type + "$", Pattern.CASE_INSENSITIVE)).locator("xpath=..");
    }
    public Locator selectedButton(String type) {
        return gameType(type).getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName(text.text("app.buttons.txtSelected")).setExact(true));
    }
    public Locator selectButton(String type) {
        return gameType(type).getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName(text.text("app.buttons.txtSelect")).setExact(true));
    }
    public Locator createButton() {
        return button(text.text("app.buttons.txtCreate")); }

    public Locator backButton() {
        return page().getByText(text.text("app.buttons.txtBack"), new Page.GetByTextOptions().setExact(true)); }

    public ChooseGameTypePage goBack() {
        backButton().click();
        return ready(new ChooseGameTypePage(page(), routes(), privacy, language));
    }
    @Override protected void waitForPageContent() {
        page().getByText(Pattern.compile("^QUEST$", Pattern.CASE_INSENSITIVE)).waitFor();
    }
    public void selectGameType(String type) {
        if (!selectedButton(type).isVisible()) selectButton(type).click();
        selectedButton(type).waitFor();
    }

    public EditingRoomPage createGame() {
        EditingRoomPage room = new EditingRoomPage(page(), routes(), privacy);
        RoomCleanup.RoomRegistration registration = RoomCleanup.prepareRoomCreation(page(), room::cancelIfStillEditing);
        createRoom(createButton());
        page().waitForCondition(() -> !page().url().contains("/create-game;view=one-player"));
        registration.created();
        room.waitUntilReady();
        return room;
    }
}
