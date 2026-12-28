package expert.nbt.nutrimind.tests.dashboard;

import expert.nbt.nutrimind.tests.BaseTest;

import expert.nbt.nutrimind.pages.game.ChooseGameTypePage;
import expert.nbt.nutrimind.pages.dashboard.DashboardPage;
import expert.nbt.nutrimind.pages.auth.LoginPage;
import expert.nbt.nutrimind.pages.dashboard.MlmEcosystemLandingPage;
import expert.nbt.nutrimind.pages.dashboard.MlmEcosystemWidget;
import expert.nbt.nutrimind.pages.referrals.PersonalReferralLinkModal;
import expert.nbt.nutrimind.pages.dashboard.PlansModal;
import expert.nbt.nutrimind.pages.dashboard.ProgressModal;
import expert.nbt.nutrimind.pages.referrals.QuestionnairesModal;

import expert.nbt.nutrimind.config.Credentials;
import expert.nbt.nutrimind.i18n.Language;
import expert.nbt.nutrimind.support.UiAssertions;
import io.qameta.allure.*;
import org.testng.annotations.Test;
import static org.testng.Assert.*;
import expert.nbt.nutrimind.support.LinkContract;
import java.net.URI;

@Epic("NutriMind")
@Feature("Smoke")
@Severity(SeverityLevel.CRITICAL)
public final class NavigationAndModalsTest extends BaseTest {

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 2: Переход по ссылке «Правила игры»")
    public void openGameRules(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openRules();
        assertTrue(game.rulesDocumentIsPdf(), "Expected: game rules are a PDF document with HTTP status 200.");
        game.closeRules();
        game.openLogoutDialog();
        LoginPage signedOut = game.confirmLogout();
        UiAssertions.urlAllowingQuery(signedOut.page(), config.game(""),
                "the user returns to the login page after logout");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 23: Открытие страницы «Личный кабинет»")
    public void openPersonalAccount(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        UiAssertions.visible(game.dashboardMenuItem(), "the Dashboard item is displayed in the navigation menu");
        DashboardPage account = game.openDashboard();
        UiAssertions.text(account.heading(), "Dashboard", "the Dashboard page heading is displayed");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 24: Открытие модального окна «Личная реферальная ссылка»")
    public void openPersonalReferralLinkModal(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        PersonalReferralLinkModal referralLink = game.openPersonalReferralLink();
        UiAssertions.text(referralLink.title(), "Personal referral link", "the Personal referral link modal title is displayed");
        UiAssertions.visible(referralLink.internalLink(), "the Internal link field is displayed");
        UiAssertions.visible(referralLink.closeButton(), "the Close button is displayed in the modal");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 25: Закрытие модального окна «Личная реферальная ссылка» с помощью кнопки Закрыть")
    public void closePersonalReferralLinkModal(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        PersonalReferralLinkModal referralLink = game.openPersonalReferralLink();
        ChooseGameTypePage gameTypes = referralLink.close();
        UiAssertions.text(gameTypes.heading(), "Choose a game type", "the game-type selection page remains displayed after closing the modal");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 26: Открытие модального окна «Опросники»")
    public void openQuestionnairesModal(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        QuestionnairesModal questionnaires = game.openQuestionnaires();
        UiAssertions.text(questionnaires.title(), "List of Questionnaires", "the List of Questionnaires modal title is displayed");
        UiAssertions.visible(questionnaires.copyButton(), "a questionnaire copy button is displayed");
        UiAssertions.visible(questionnaires.closeButton(), "the Close button is displayed in the modal");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 27: Закрытие модального окна «Опросники» кнопкой Закрыть")
    public void closeQuestionnairesModal(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        QuestionnairesModal questionnaires = game.openQuestionnaires();
        ChooseGameTypePage gameTypes = questionnaires.close();
        UiAssertions.text(gameTypes.heading(), "Choose a game type", "the game-type selection page remains displayed after closing the modal");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 28: Открытие модального окна «Тарифы»")
    public void openPlansModal(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        PlansModal plans = game.openPlans();
        UiAssertions.text(plans.title(), "Plans", "the Plans modal title is displayed");
        UiAssertions.count(plans.cards(), 4, "four plan cards are displayed");
        UiAssertions.count(plans.chooseButtons(), 4, "each plan card has a Choose button");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 29: Закрытие модального окна «Тарифы» кнопкой Закрыть")
    public void closePlansModal(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        PlansModal plans = game.openPlans();
        ChooseGameTypePage gameTypes = plans.close();
        UiAssertions.text(gameTypes.heading(), "Choose a game type", "the game-type selection page remains displayed after closing the modal");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 30: Открытие модального окна «Успеваемость»")
    public void openProgressModal(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        ProgressModal progress = game.openProgress();
        UiAssertions.text(progress.title(), "Progress", "the Progress modal title is displayed");
        UiAssertions.visible(progress.idColumn(), "the ID progress column is displayed");
        UiAssertions.visible(progress.nameColumn(), "the Name progress column is displayed");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 31: Закрытие модального окна «Успеваемость»")
    public void closeProgressModal(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        ProgressModal progress = game.openProgress();
        ChooseGameTypePage gameTypes = progress.continueToGameTypes();
        UiAssertions.text(gameTypes.heading(), "Choose a game type", "the game-type selection page remains displayed after continuing");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 39: Закрытие модального окна «Личная реферальная ссылка» с помощью крестика")
    public void closePersonalReferralLinkModalByCross(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        PersonalReferralLinkModal referralLink = game.openPersonalReferralLink();
        ChooseGameTypePage gameTypes = referralLink.close();
        UiAssertions.text(gameTypes.heading(), "Choose a game type", "the game-type selection page remains displayed after closing the modal with the cross");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 40: Отрытие страницы Личный кабинет при нажатии на кнопку Личный кабинет")
    public void openDashboardFromPersonalReferralLinkModal(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        PersonalReferralLinkModal referralLink = game.openPersonalReferralLink();
        DashboardPage dashboard = referralLink.openDashboard();
        UiAssertions.text(dashboard.heading(), "Dashboard", "the Dashboard page opens from the Personal referral link modal");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 41: Закрытие модального окна Опросники с помощью крестика")
    public void closeQuestionnairesModalByCross(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        QuestionnairesModal questionnaires = game.openQuestionnaires();
        ChooseGameTypePage gameTypes = questionnaires.close();
        UiAssertions.text(gameTypes.heading(), "Choose a game type", "the game-type selection page remains displayed after closing the modal with the cross");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 51: Переход к списку опросников из раздела «Личная реферальная ссылка»")
    public void openQuestionnairesFromPersonalReferralLink(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        PersonalReferralLinkModal referralLink = game.openPersonalReferralLink();
        QuestionnairesModal questionnaires = referralLink.openQuestionnaires();
        UiAssertions.text(questionnaires.title(), "List of Questionnaires", "the list of questionnaires opens from the Personal referral link modal");
        UiAssertions.visible(questionnaires.copyButton(), "the available questionnaires are displayed");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 52: Закрытие модального окна «Тарифы» иконкой крестик")
    public void closePlansModalByCross(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        PlansModal plans = game.openPlans();
        ChooseGameTypePage gameTypes = plans.closeByCross();
        UiAssertions.text(gameTypes.heading(), "Choose a game type", "the game-type selection page remains displayed after closing Plans with the cross");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 57: Переход в раздел «Успешность» и продолжение работы")
    public void openProgressAndContinue(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        ProgressModal progress = game.openProgress();
        UiAssertions.text(progress.title(), "Progress", "the Progress information window is displayed");
        ChooseGameTypePage gameTypes = progress.continueToGameTypes();
        UiAssertions.text(gameTypes.heading(), "Choose a game type", "the Progress information window closes after continuing");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 58: Открытие информационного виджета MLM-экосистемы")
    public void openMlmEcosystemWidget(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        MlmEcosystemWidget widget = game.openMlmEcosystemWidget();
        String expectedReferralId = game.referralIdentifier();
        URI referralLink = widget.externalLinkUri(expectedReferralId);
        assertEquals(referralLink.getHost(), "nutrimind.game.nbt.expert",
                "The widget must use the NutriMind referral host");
        assertTrue(LinkContract.hasReferralId(referralLink, expectedReferralId),
                "The widget must preserve the current account's dynamic referral ID");
        UiAssertions.containsText(widget.information(), "Register in the",
                "the widget contains the registration message");
        UiAssertions.text(widget.externalLink(), "MLM ecosystem",
                "the widget displays the MLM ecosystem link");
        UiAssertions.containsText(widget.information(), "and build your structure",
                "the widget contains the structure message");
        UiAssertions.visible(widget.externalLink(), "the external ecosystem link is displayed in the widget");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 59: Закрытие информационного виджета MLM-экосистемы")
    public void closeMlmEcosystemWidget(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        MlmEcosystemWidget widget = game.openMlmEcosystemWidget();
        UiAssertions.visible(widget.information(), "the MLM ecosystem information widget opens");
        widget.close();
        UiAssertions.hidden(widget.information(), "the MLM ecosystem information widget closes");
        UiAssertions.visible(widget.openButton(), "the green button to reopen the MLM ecosystem widget remains available");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 60: Переход по ссылке «MLM ecosystem» из информационного виджета")
    public void openMlmEcosystemFromWidget(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        MlmEcosystemWidget widget = game.openMlmEcosystemWidget();
        MlmEcosystemLandingPage landing = widget.openMlmEcosystem();
        assertTrue(landing.isNutriMindLandingPage(),
                "Expected: the MLM ecosystem link opens the NutriMind landing page in a new tab.");
        UiAssertions.visible(landing.documentBody(), "the NutriMind landing page loads in the new tab");
    }
}
