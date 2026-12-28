package expert.nbt.nutrimind.pages.game;

import expert.nbt.nutrimind.pages.BasePage;
import expert.nbt.nutrimind.pages.dashboard.DashboardPage;
import expert.nbt.nutrimind.components.LanguageSwitcher;
import expert.nbt.nutrimind.pages.auth.LoginPage;
import expert.nbt.nutrimind.pages.dashboard.MlmEcosystemWidget;
import expert.nbt.nutrimind.pages.referrals.PersonalReferralLinkModal;
import expert.nbt.nutrimind.pages.dashboard.PlansModal;
import expert.nbt.nutrimind.pages.dashboard.ProgressModal;
import expert.nbt.nutrimind.pages.referrals.QuestionnairesModal;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import expert.nbt.nutrimind.config.TestConfig;
import expert.nbt.nutrimind.i18n.Language;
import expert.nbt.nutrimind.i18n.UiText;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import java.nio.charset.StandardCharsets;
import java.net.URI;
import expert.nbt.nutrimind.support.LinkContract;

@SuppressWarnings("resource")
public final class ChooseGameTypePage extends BasePage {
    private final Runnable privacy;
    private final Runnable onLogout;
    private Language language;
    private Page rulesPage;
    private Download rulesDownload;
    private String rulesOrigin;

    public ChooseGameTypePage(Page page, TestConfig routes, Runnable privacy) {
        this(page, routes, privacy, Language.EN);
    }
    public ChooseGameTypePage(Page page, TestConfig routes, Runnable privacy, Language language) {
        this(page, routes, privacy, language, () -> { });
    }
    public ChooseGameTypePage(Page page, TestConfig routes, Runnable privacy, Language language, Runnable onLogout) {
        super(page, routes);
        this.privacy = privacy;
        this.language = language;
        this.onLogout = onLogout;
    }
    public Locator heading() {
        return page().getByText(new UiText(language).text("app.stenOne.txtTitle"),
                new Page.GetByTextOptions().setExact(true));
    }
    public void selectLanguage(Language expected) {
        UiText translated = new UiText(expected);
        new LanguageSwitcher(page()).select(expected,
                page().getByText(translated.text("app.stenOne.txtTitle"), new Page.GetByTextOptions().setExact(true)));
        language = expected;
    }
    public Locator gameOption(String key) {
        return page().getByText(new UiText(language).text(key), new Page.GetByTextOptions().setExact(true))
                .filter(new Locator.FilterOptions().setVisible(true));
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

    /** Checks the opened rules resource without exposing popup/download or HTTP details to a test. */
    public boolean rulesDocumentIsPdf() {
        if (rulesPage == null && rulesDownload == null) return false;
        String contentUrl = rulesDownload != null ? rulesDownload.url() : rulesPage.url();
        APIResponse response = page().request().get(contentUrl);
        try {
            return response.status() == 200
                    && new String(response.body(), StandardCharsets.US_ASCII).startsWith("%PDF-");
        } finally {
            response.dispose();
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
                .setName(navigationText("logout")).setExact(true)).click();
        logoutDialog().waitFor();
    }

    public void openNavigationMenu() {
        language = currentLanguage();
        page().getByRole(AriaRole.BUTTON).filter(new Locator.FilterOptions()
                .setHas(page().getByText("menu", new Page.GetByTextOptions().setExact(true)))).click();
    }

    public Locator dashboardMenuItem() {
        return page().getByRole(AriaRole.MENUITEM, new Page.GetByRoleOptions()
                .setName(navigationText("dashboard")).setExact(true));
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
                .setName(new UiText(language).text("app.profile.txtProgress")).setExact(true));
    }

    public ProgressModal openProgress() {
        progressMenuItem().click();
        return ready(new ProgressModal(page(), routes(), privacy, language));
    }

    public MlmEcosystemWidget openMlmEcosystemWidget() {
        MlmEcosystemWidget widget = new MlmEcosystemWidget(page(), routes(), language);
        widget.open();
        return widget;
    }

    public String referralIdentifier() {
        return LinkContract.requireReferralId(URI.create(page().url()));
    }

    private Language currentLanguage() {
        return new LanguageSwitcher(page()).currentLanguage();
    }
    private String navigationText(String key) {
        if (language.equals(Language.EN)) {
            return switch (key) {
                case "logout" -> "Log out";
                case "dashboard" -> "Dashboard";
                case "confirm" -> "Yes";
                default -> throw new IllegalArgumentException("Unknown navigation text key");
            };
        }
        if (language.equals(Language.UK)) {
            return switch (key) {
                case "logout" -> "Вийти із системи";
                case "dashboard" -> "Особистий кабінет";
                case "confirm" -> "Так";
                default -> throw new IllegalArgumentException("Unknown navigation text key");
            };
        }
        throw new IllegalStateException("Navigation text is not yet verified for " + language.code());
    }
    public LoginPage confirmLogout() {
        logoutDialog().getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions()
                .setName(navigationText("confirm")).setExact(true)).click();
        onLogout.run();
        LoginPage signedOut = new LoginPage(page(), routes(), privacy, onLogout);
        signedOut.selectLanguage(language);
        return signedOut;
    }
    public CreateNewGameSoloPage chooseSoloGame() {
        page().getByText(Pattern.compile("^Play solo$", Pattern.CASE_INSENSITIVE))
                .filter(new Locator.FilterOptions().setVisible(true)).locator("xpath=..").click();
        return ready(new CreateNewGameSoloPage(page(), routes(), privacy, language));
    }
    public CreateNewGamePlayInTeamPage chooseTeamGame() {
        page().getByText(Pattern.compile("^Play in a team$", Pattern.CASE_INSENSITIVE))
                .filter(new Locator.FilterOptions().setVisible(true)).locator("xpath=..").click();
        CreateNewGamePlayInTeamPage teamGame = new CreateNewGamePlayInTeamPage(page(), routes(), privacy, language);
        teamGame.waitForRoleSelection();
        return teamGame;
    }
}
