package expert.nbt.nutrimind.pages.referrals;

import expert.nbt.nutrimind.pages.BasePage;
import expert.nbt.nutrimind.pages.game.ChooseGameTypePage;
import expert.nbt.nutrimind.components.ClipboardComponent;
import expert.nbt.nutrimind.pages.dashboard.DashboardPage;
import expert.nbt.nutrimind.components.DialogComponent;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.AriaRole;
import expert.nbt.nutrimind.config.TestConfig;
import expert.nbt.nutrimind.support.LinkContract;

@SuppressWarnings("resource")
public final class PersonalReferralLinkModal extends BasePage {
    private final Runnable privacy;
    private final DialogComponent dialog;
    private final ClipboardComponent clipboard;

    public PersonalReferralLinkModal(Page page, TestConfig routes, Runnable privacy) {
        super(page, routes);
        this.privacy = privacy;
        this.dialog = new DialogComponent(page, "Personal referral link");
        this.clipboard = new ClipboardComponent(page, routes);
    }

    private Locator dialog() {
        return dialog.root();
    }

    public Locator title() {
        return dialog.heading();
    }

    public Locator internalLink() {
        return dialog().getByText("Internal link", new Locator.GetByTextOptions().setExact(true));
    }

    public Locator closeButton() {
        return dialog().getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Close").setExact(true));
    }

    public Locator dashboardButton() {
        return dialog().getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Dashboard").setExact(true));
    }

    public Locator questionnairesButton() {
        return dialog().locator(".block-inquiries .icon-arrow > svg");
    }

    public String copyInternalReferralLink() {
        internalLink().waitFor();
        return copyReferralLink(0);
    }

    public String copyQuestionnaireReferralLink() {
        questionnairesButton().waitFor();
        return copyReferralLink(1);
    }

    private String copyReferralLink(int position) {
        Locator copyButtons = dialog().getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Clear").setExact(true));
        if (copyButtons.count() <= position) {
            throw new IllegalStateException("The requested referral link copy button is missing");
        }
        return clipboard.copyFrom(copyButtons.nth(position));
    }

    public ReferralLinkPage openCopiedInternalReferralLink(String referralUrl) {
        return openCopiedReferralLink(referralUrl);
    }

    public ReferralLinkPage openCopiedQuestionnaireReferralLink(String referralUrl) {
        return openCopiedReferralLink(referralUrl);
    }

    private ReferralLinkPage openCopiedReferralLink(String referralUrl) {
        LinkContract.requireHttpUrl(referralUrl);
        Page referralPage = page().context().newPage();
        try {
            referralPage.navigate(referralUrl);
        } catch (PlaywrightException failure) {
            throw new IllegalStateException("The copied referral page could not be opened ("
                    + failure.getClass().getSimpleName() + ")");
        }
        return ready(new ReferralLinkPage(referralPage, routes()));
    }

    public ChooseGameTypePage close() {
        closeButton().click();
        dialog.waitUntilClosed();
        return ready(new ChooseGameTypePage(page(), routes(), privacy));
    }

    public DashboardPage openDashboard() {
        dashboardButton().click();
        return ready(new DashboardPage(page(), routes()));
    }

    public QuestionnairesModal openQuestionnaires() {
        questionnairesButton().click();
        return ready(new QuestionnairesModal(page(), routes(), privacy));
    }

    @Override protected void waitForPageContent() {
        title().waitFor();
    }
}
