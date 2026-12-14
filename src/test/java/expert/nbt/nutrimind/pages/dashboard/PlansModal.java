package expert.nbt.nutrimind.pages.dashboard;

import expert.nbt.nutrimind.pages.BasePage;
import expert.nbt.nutrimind.pages.game.ChooseGameTypePage;
import expert.nbt.nutrimind.components.DialogComponent;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import expert.nbt.nutrimind.config.TestConfig;

@SuppressWarnings("resource")
public final class PlansModal extends BasePage {
    private final Runnable privacy;
    private final DialogComponent dialog;

    public PlansModal(Page page, TestConfig routes, Runnable privacy) {
        super(page, routes);
        this.privacy = privacy;
        this.dialog = new DialogComponent(page, "Plans");
    }

    private Locator dialog() {
        return dialog.root();
    }

    public Locator title() {
        return dialog.heading();
    }

    public Locator cards() {
        return dialog().locator(".tariffs-info");
    }

    public Locator chooseButtons() {
        return dialog().getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Choose").setExact(true));
    }

    public Locator planTitle(String planName) {
        return planCard(planName).getByText(planName, new Locator.GetByTextOptions().setExact(true));
    }

    public Locator playerManagementFeature(String planName) {
        return planCard(planName).getByText("Player management", new Locator.GetByTextOptions().setExact(true));
    }

    public void scrollPlanToPlayerManagement(String planName) {
        planCard(planName).hover();
        playerManagementFeature(planName).scrollIntoViewIfNeeded();
    }

    private Locator planCard(String planName) {
        return cards().filter(new Locator.FilterOptions().setHasText(planName));
    }

    public Locator closeButton() {
        return dialog().getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Close").setExact(true));
    }

    public ChooseGameTypePage close() {
        closeButton().click();
        dialog.waitUntilClosed();
        return ready(new ChooseGameTypePage(page(), routes(), privacy));
    }

    public ChooseGameTypePage closeByCross() {
        closeButton().click();
        dialog.waitUntilClosed();
        return ready(new ChooseGameTypePage(page(), routes(), privacy));
    }

    @Override protected void waitForPageContent() {
        title().waitFor();
        cards().nth(3).waitFor();
    }
}
