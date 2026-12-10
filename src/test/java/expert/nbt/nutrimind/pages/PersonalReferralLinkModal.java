package expert.nbt.nutrimind.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import expert.nbt.nutrimind.config.TestConfig;
import java.util.List;

@SuppressWarnings("resource")
public final class PersonalReferralLinkModal extends BasePage {
    private final Runnable privacy;

    public PersonalReferralLinkModal(Page page, TestConfig routes, Runnable privacy) {
        super(page, routes);
        this.privacy = privacy;
    }

    private Locator dialog() {
        return page().getByRole(AriaRole.DIALOG).filter(new Locator.FilterOptions()
                .setHasText("Personal referral link"));
    }

    public Locator title() {
        return dialog().getByText("Personal referral link", new Locator.GetByTextOptions().setExact(true));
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
        return copyReferralLink(0);
    }

    public String copyQuestionnaireReferralLink() {
        return copyReferralLink(1);
    }

    private String copyReferralLink(int position) {
        page().context().grantPermissions(List.of("clipboard-read", "clipboard-write"));
        dialog().getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Clear").setExact(true)).nth(position).click();
        page().waitForCondition(() -> !clipboardText().isBlank());
        return clipboardText();
    }

    public ReferralLinkPage openCopiedInternalReferralLink(String referralUrl) {
        return openCopiedReferralLink(referralUrl);
    }

    public ReferralLinkPage openCopiedQuestionnaireReferralLink(String referralUrl) {
        return openCopiedReferralLink(referralUrl);
    }

    private ReferralLinkPage openCopiedReferralLink(String referralUrl) {
        Page referralPage = page().context().newPage();
        referralPage.navigate(referralUrl);
        return new ReferralLinkPage(referralPage, routes());
    }

    public ChooseGameTypePage close() {
        closeButton().click();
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

    private String clipboardText() {
        return (String) page().evaluate("() => navigator.clipboard.readText()");
    }

    @Override protected void waitForPageContent() {
        title().waitFor();
    }
}
