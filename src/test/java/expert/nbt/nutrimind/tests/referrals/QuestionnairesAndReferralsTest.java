package expert.nbt.nutrimind.tests.referrals;

import expert.nbt.nutrimind.tests.BaseTest;

import expert.nbt.nutrimind.pages.game.ChooseGameTypePage;
import expert.nbt.nutrimind.pages.referrals.PersonalReferralLinkModal;
import expert.nbt.nutrimind.pages.referrals.QuestionnairePage;
import expert.nbt.nutrimind.pages.referrals.QuestionnairesModal;
import expert.nbt.nutrimind.pages.referrals.ReferralLinkPage;

import expert.nbt.nutrimind.config.Credentials;
import expert.nbt.nutrimind.i18n.Language;
import expert.nbt.nutrimind.support.UiAssertions;
import expert.nbt.nutrimind.support.LinkContract;
import io.qameta.allure.*;
import java.net.URI;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

@Epic("NutriMind")
@Feature("Smoke")
@Severity(SeverityLevel.CRITICAL)
public final class QuestionnairesAndReferralsTest extends BaseTest {

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 42: Копирование и открытие ссылки опросника «О чём говорит твоё тело?»")
    public void copyAndOpenFirstQuestionnaireLink(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        QuestionnairesModal questionnaires = game.openQuestionnaires();
        String questionnaireUrl = questionnaires.copyFirstQuestionnaireLink();
        URI copiedUri = LinkContract.requireHttpUrl(questionnaireUrl);
        QuestionnairePage questionnaire = questionnaires.openCopiedQuestionnaire(questionnaireUrl);
        LinkContract.requireSameOriginAndPath(copiedUri, questionnaire.currentUri());
        assertFalse(questionnaire.title().isBlank(), "Expected: the opened questionnaire page has a title. Actual: it is blank.");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 43: Копирование и открытие ссылки опросника «Куда исчезает твоя энергия?»")
    public void copyAndOpenSecondQuestionnaireLink(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        QuestionnairesModal questionnaires = game.openQuestionnaires();
        String questionnaireUrl = questionnaires.copySecondQuestionnaireLink();
        URI copiedUri = LinkContract.requireHttpUrl(questionnaireUrl);
        QuestionnairePage questionnaire = questionnaires.openCopiedQuestionnaire(questionnaireUrl);
        LinkContract.requireSameOriginAndPath(copiedUri, questionnaire.currentUri());
        assertFalse(questionnaire.title().isBlank(), "Expected: the opened questionnaire page has a title. Actual: it is blank.");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 44: Копирование и открытие ссылки опросника «Почему вы просыпаетесь уже с чувством усталости?»")
    public void copyAndOpenThirdQuestionnaireLink(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        QuestionnairesModal questionnaires = game.openQuestionnaires();
        String questionnaireUrl = questionnaires.copyQuestionnaireLink(3);
        URI copiedUri = LinkContract.requireHttpUrl(questionnaireUrl);
        QuestionnairePage questionnaire = questionnaires.openCopiedQuestionnaire(questionnaireUrl);
        LinkContract.requireSameOriginAndPath(copiedUri, questionnaire.currentUri());
        assertFalse(questionnaire.title().isBlank(), "Expected: the questionnaire page loads. Actual: the page title is empty.");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 45: Копирование и открытие ссылки опросника «Почему вес растёт, даже если вы едите немного?»")
    public void copyAndOpenFourthQuestionnaireLink(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        QuestionnairesModal questionnaires = game.openQuestionnaires();
        String questionnaireUrl = questionnaires.copyQuestionnaireLink(4);
        URI copiedUri = LinkContract.requireHttpUrl(questionnaireUrl);
        QuestionnairePage questionnaire = questionnaires.openCopiedQuestionnaire(questionnaireUrl);
        LinkContract.requireSameOriginAndPath(copiedUri, questionnaire.currentUri());
        assertFalse(questionnaire.title().isBlank(), "Expected: the questionnaire page loads. Actual: the page title is empty.");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 46: Копирование и открытие ссылки опросника «Почему к вечеру живот становится больше, хотя вы не переедаете?»")
    public void copyAndOpenFifthQuestionnaireLink(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        QuestionnairesModal questionnaires = game.openQuestionnaires();
        String questionnaireUrl = questionnaires.copyQuestionnaireLink(5);
        URI copiedUri = LinkContract.requireHttpUrl(questionnaireUrl);
        QuestionnairePage questionnaire = questionnaires.openCopiedQuestionnaire(questionnaireUrl);
        LinkContract.requireSameOriginAndPath(copiedUri, questionnaire.currentUri());
        assertFalse(questionnaire.title().isBlank(), "Expected: the questionnaire page loads. Actual: the page title is empty.");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 47: Копирование и открытие ссылки опросника «Почему вы стали забывать простые вещи?»")
    public void copyAndOpenSixthQuestionnaireLink(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        QuestionnairesModal questionnaires = game.openQuestionnaires();
        String questionnaireUrl = questionnaires.copyQuestionnaireLink(6);
        URI copiedUri = LinkContract.requireHttpUrl(questionnaireUrl);
        QuestionnairePage questionnaire = questionnaires.openCopiedQuestionnaire(questionnaireUrl);
        LinkContract.requireSameOriginAndPath(copiedUri, questionnaire.currentUri());
        assertFalse(questionnaire.title().isBlank(), "Expected: the questionnaire page loads. Actual: the page title is empty.");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 48: Копирование и открытие ссылки опросника «Почему лицо выглядит уставшим даже после отдыха?»")
    public void copyAndOpenSeventhQuestionnaireLink(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        QuestionnairesModal questionnaires = game.openQuestionnaires();
        String questionnaireUrl = questionnaires.copyQuestionnaireLink(7);
        URI copiedUri = LinkContract.requireHttpUrl(questionnaireUrl);
        QuestionnairePage questionnaire = questionnaires.openCopiedQuestionnaire(questionnaireUrl);
        LinkContract.requireSameOriginAndPath(copiedUri, questionnaire.currentUri());
        assertFalse(questionnaire.title().isBlank(), "Expected: the questionnaire page loads. Actual: the page title is empty.");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 49: Копирование и открытие внутренней реферальной ссылки")
    public void copyAndOpenInternalReferralLink(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        PersonalReferralLinkModal referralLink = game.openPersonalReferralLink();
        String referralUrl = referralLink.copyInternalReferralLink();
        URI copiedUri = LinkContract.requireHttpUrl(referralUrl);
        ReferralLinkPage referralPage = referralLink.openCopiedInternalReferralLink(referralUrl);
        LinkContract.requireSameOriginAndPath(copiedUri, referralPage.currentUri());
        assertFalse(referralPage.currentUri().getPath().isBlank(), "Expected: the internal referral page has a path.");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 50: Копирование и открытие реферальной ссылки на опросники")
    public void copyAndOpenQuestionnaireReferralLink(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        PersonalReferralLinkModal referralLink = game.openPersonalReferralLink();
        String referralUrl = referralLink.copyQuestionnaireReferralLink();
        URI copiedUri = LinkContract.requireHttpUrl(referralUrl);
        String expectedReferralId = LinkContract.requireReferralId(copiedUri);
        ReferralLinkPage referralPage = referralLink.openCopiedQuestionnaireReferralLink(referralUrl);
        LinkContract.requireSameOriginAndPath(copiedUri, referralPage.currentUri());
        assertTrue(referralPage.isQuestionnairesPage(), "Expected: the copied referral link opens the questionnaires page.");
        assertTrue(referralPage.hasReferralIdentifier(expectedReferralId), "Expected: the copied referral identifier is retained on the opened page.");
    }
}
