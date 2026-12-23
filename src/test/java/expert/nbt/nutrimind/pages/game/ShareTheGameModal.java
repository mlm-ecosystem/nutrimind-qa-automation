package expert.nbt.nutrimind.pages.game;

import expert.nbt.nutrimind.pages.BasePage;
import expert.nbt.nutrimind.components.DialogComponent;
import expert.nbt.nutrimind.components.ClipboardComponent;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import expert.nbt.nutrimind.config.TestConfig;

@SuppressWarnings("resource")
public final class ShareTheGameModal extends BasePage {
    private final Runnable privacy;
    private final DialogComponent dialog;

    public ShareTheGameModal(Page page, TestConfig routes, Runnable privacy) {
        super(page, routes);
        this.privacy = privacy;
        this.dialog = new DialogComponent(page, "Share the game");
    }

    private Locator dialog() {
        return dialog.root();
    }

    public Locator title() {
        return dialog.heading();
    }

    public Locator copyButton() {
        return dialog().getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Clear").setExact(true));
    }

    public String copyInvitationLink() {
        return new ClipboardComponent(page(), routes()).copyFrom(copyButton());
    }

    public Locator closeButton() {
        return dialog().getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Close").setExact(true));
    }

    public Locator closeIcon() {
        return dialog().locator("h2[mat-dialog-title] svg");
    }

    public WaitingForPlayersPage closeWithX() {
        closeIcon().click();
        dialog.waitUntilClosed();
        return ready(new WaitingForPlayersPage(page(), routes(), privacy));
    }

    public WaitingForPlayersPage close() {
        closeButton().click();
        dialog.waitUntilClosed();
        return ready(new WaitingForPlayersPage(page(), routes(), privacy));
    }

    @Override protected void waitForPageContent() {
        title().waitFor();
    }
}
