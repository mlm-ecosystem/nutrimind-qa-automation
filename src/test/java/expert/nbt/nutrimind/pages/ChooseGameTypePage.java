package expert.nbt.nutrimind.pages;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import expert.nbt.nutrimind.config.TestConfig;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.regex.Pattern;

@SuppressWarnings("resource")
public final class ChooseGameTypePage extends BasePage {
    private final Runnable privacy;
    private String language;
    private Page rulesPage;
    private Download rulesDownload;
    private String rulesOrigin;

    public ChooseGameTypePage(Page page, TestConfig routes, Runnable privacy) {
        super(page, routes); this.privacy = privacy;
    }
    public Locator heading() {
        return page().getByText(Pattern.compile("^(Оберіть тип гри|Choose a game (type|mode))$"));
    }
    public Locator gameOptions() {
        return page().getByText(Pattern.compile("^Play (solo|in a team)$", Pattern.CASE_INSENSITIVE))
                .filter(new Locator.FilterOptions().setVisible(true));
    }
    public Locator rulesLink() { return link("Rules of the game"); }
    public Locator logoutDialog() { return page().getByRole(AriaRole.DIALOG); }
    @Override protected void waitForPageContent() { heading().waitFor(); }

    public APIResponse openRules() {
        rulesOrigin = page().url();
        rulesPage = page();
        rulesDownload = null;
        Consumer<Download> onDownload = downloaded -> rulesDownload = downloaded;
        Consumer<Page> onPopup = opened -> {
            rulesPage = opened;
            opened.onDownload(onDownload);
        };
        page().onDownload(onDownload);
        page().onPopup(onPopup);
        try {
            rulesLink().click();
            page().waitForCondition(() -> rulesDownload != null
                    || (rulesPage != page() && !rulesPage.url().equals("about:blank"))
                    || !page().url().equals(rulesOrigin));
            String contentUrl;
            if (rulesDownload != null) {
                rulesDownload.path();
                contentUrl = rulesDownload.url();
            } else {
                rulesPage.waitForLoadState();
                contentUrl = rulesPage.url();
            }
            return page().request().get(contentUrl);
        } finally {
            page().offDownload(onDownload);
            page().offPopup(onPopup);
            if (rulesPage != page() && !rulesPage.isClosed()) rulesPage.offDownload(onDownload);
        }
    }
    public void closeRules() {
        if (rulesPage != null && rulesPage != page() && !rulesPage.isClosed()) rulesPage.close();
        if (rulesOrigin != null && !page().url().equals(rulesOrigin)) page().goBack();
        waitUntilReady();
    }
    public void openLogoutDialog() {
        language = currentLanguage();
        openNavigationMenu();
        page().getByRole(AriaRole.MENUITEM, new Page.GetByRoleOptions()
                .setName(language.equals("EN") ? "Log out" : "Вийти із системи").setExact(true)).click();
        logoutDialog().waitFor();
    }

    public void openNavigationMenu() {
        language = currentLanguage();
        page().getByRole(AriaRole.BUTTON).filter(new Locator.FilterOptions()
                .setHas(page().getByText("menu", new Page.GetByTextOptions().setExact(true)))).click();
    }

    public Locator dashboardMenuItem() {
        return page().getByRole(AriaRole.MENUITEM, new Page.GetByRoleOptions()
                .setName(language.equals("EN") ? "Dashboard" : "Особистий кабінет").setExact(true));
    }

    public DashboardPage openDashboard() {
        dashboardMenuItem().click();
        return ready(new DashboardPage(page(), routes()));
    }

    public Locator personalReferralLinkMenuItem() {
        return page().getByRole(AriaRole.MENUITEM, new Page.GetByRoleOptions()
                .setName("Personal referral link").setExact(true));
    }

    public PersonalReferralLinkModal openPersonalReferralLink() {
        personalReferralLinkMenuItem().click();
        return ready(new PersonalReferralLinkModal(page(), routes(), privacy));
    }

    public Locator questionnairesMenuItem() {
        return page().getByRole(AriaRole.MENUITEM, new Page.GetByRoleOptions()
                .setName("Questionnaires").setExact(true));
    }

    public QuestionnairesModal openQuestionnaires() {
        questionnairesMenuItem().click();
        return ready(new QuestionnairesModal(page(), routes(), privacy));
    }

    public Locator plansMenuItem() {
        return page().getByRole(AriaRole.MENUITEM, new Page.GetByRoleOptions()
                .setName("Plans").setExact(true));
    }

    public PlansModal openPlans() {
        plansMenuItem().click();
        return ready(new PlansModal(page(), routes(), privacy));
    }

    public Locator progressMenuItem() {
        return page().getByRole(AriaRole.MENUITEM, new Page.GetByRoleOptions()
                .setName("Progress").setExact(true));
    }

    public ProgressModal openProgress() {
        progressMenuItem().click();
        return ready(new ProgressModal(page(), routes(), privacy));
    }

    public MlmEcosystemWidget openMlmEcosystemWidget() {
        MlmEcosystemWidget widget = new MlmEcosystemWidget(page(), routes());
        widget.open();
        return widget;
    }

    private String currentLanguage() {
        return page().getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName(Pattern.compile("^(UK|EN)$", Pattern.CASE_INSENSITIVE)))
                .innerText().trim().toUpperCase(Locale.ROOT);
    }
    public LoginPage confirmLogout() {
        logoutDialog().getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions()
                .setName(language.equals("EN") ? "Yes" : "Так").setExact(true)).click();
        LoginPage signedOut = new LoginPage(page(), routes(), privacy);
        signedOut.selectLanguage(language);
        return signedOut;
    }
    public CreateNewGameSoloPage chooseSoloGame() {
        page().getByText(Pattern.compile("^Play solo$", Pattern.CASE_INSENSITIVE))
                .filter(new Locator.FilterOptions().setVisible(true)).locator("xpath=..").click();
        return ready(new CreateNewGameSoloPage(page(), routes(), privacy));
    }
    public CreateNewGamePlayInTeamPage chooseTeamGame() {
        page().getByText(Pattern.compile("^Play in a team$", Pattern.CASE_INSENSITIVE))
                .filter(new Locator.FilterOptions().setVisible(true)).locator("xpath=..").click();
        return new CreateNewGamePlayInTeamPage(page(), routes(), privacy);
    }
}
