package expert.nbt.nutrimind.pages.game;

import expert.nbt.nutrimind.pages.BasePage;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import expert.nbt.nutrimind.config.TestConfig;
import java.util.regex.Pattern;

@SuppressWarnings("resource")
public final class JoinTheGamePage extends BasePage {
    private final Runnable privacy;

    public JoinTheGamePage(Page page, TestConfig routes, Runnable privacy) {
        super(page, routes);
        this.privacy = privacy;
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
        page().getByText("Join the game", new Page.GetByTextOptions().setExact(true)).waitFor();
    }
}
