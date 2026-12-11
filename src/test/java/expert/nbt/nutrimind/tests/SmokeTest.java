package expert.nbt.nutrimind.tests;

import com.microsoft.playwright.APIResponse;
import expert.nbt.nutrimind.config.Credentials;
import expert.nbt.nutrimind.pages.ChooseGameTypePage;
import expert.nbt.nutrimind.pages.LoginPage;
import expert.nbt.nutrimind.pages.RecoveryPage;
import expert.nbt.nutrimind.pages.RegistrationPage;
import expert.nbt.nutrimind.pages.CreateNewGameSoloPage;
import expert.nbt.nutrimind.pages.CreateNewGamePlayInTeamPage;
import expert.nbt.nutrimind.pages.EditingRoomPage;
import expert.nbt.nutrimind.pages.WaitingForPlayersPage;
import expert.nbt.nutrimind.pages.ShareTheGameModal;
import expert.nbt.nutrimind.pages.JoinTheGamePage;
import expert.nbt.nutrimind.pages.DashboardPage;
import expert.nbt.nutrimind.pages.PersonalReferralLinkModal;
import expert.nbt.nutrimind.pages.QuestionnairesModal;
import expert.nbt.nutrimind.pages.QuestionnairePage;
import expert.nbt.nutrimind.pages.ReferralLinkPage;
import expert.nbt.nutrimind.pages.PlansModal;
import expert.nbt.nutrimind.pages.ProgressModal;
import expert.nbt.nutrimind.pages.GameBoardPage;
import expert.nbt.nutrimind.pages.GoalDescriptionModal;
import expert.nbt.nutrimind.pages.QuitGameModal;
import expert.nbt.nutrimind.pages.MlmEcosystemWidget;
import expert.nbt.nutrimind.pages.MlmEcosystemLandingPage;
import expert.nbt.nutrimind.support.UiAssertions;
import io.qameta.allure.*;
import java.nio.charset.StandardCharsets;
import java.net.URI;
import java.util.UUID;
import java.util.regex.Pattern;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

@Epic("NutriMind")
@Feature("Smoke")
@Severity(SeverityLevel.CRITICAL)
public final class SmokeTest extends BaseTest {
    @DataProvider(name = "primaryUser")
    public Object[][] primaryUser() { return new Object[][]{{config.primary()}}; }

    @DataProvider(name = "secondaryUser")
    public Object[][] secondaryUser() { return new Object[][]{{config.secondary()}}; }

    @Test(groups = "smoke", description = "Smoke - 1: Смена языка интерфейса")
    public void changeInterfaceLanguage() {
        String[][] translations = {
                {"RU", "Трансформационная игра"},
                {"UK", "Трансформаційна гра"},
                {"EN", "Transformation game"}
        };
        login().open();
        login().selectLanguage("UK");
        for (String[] expected : translations) {
            login().selectLanguage(expected[0]);
            UiAssertions.visible(login().title(), "the login title is visible in " + expected[0]);
            UiAssertions.text(login().subtitle(), expected[1], "the subtitle is translated to " + expected[1]);
        }
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 2: Переход по ссылке «Правила игры»")
    public void openGameRules(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        try {
            APIResponse response = game.openRules();
            try {
                assertEquals(response.status(), 200, "Expected: game rules load without an HTTP error. Actual HTTP status: " + response.status() + ".");
                assertTrue(new String(response.body(), StandardCharsets.US_ASCII).startsWith("%PDF-"), "Expected: game rules are a PDF document. Actual: response is not a PDF.");
            } finally { response.dispose(); }
        } finally { game.closeRules(); }
        game.openLogoutDialog();
        LoginPage signedOut = game.confirmLogout();
        UiAssertions.url(signedOut.page(), Pattern.compile("^" + Pattern.quote(config.game("")) + "(?:\\?.*)?$"),
                "the user returns to the login page after logout");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 3: Авторизация с валидными учетными данными")
    public void loginWithValidCredentials(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        UiAssertions.url(game.page(), Pattern.compile("^https?://[^/?#]+/step-one(?:\\?.*)?$"), "successful login opens the game-type selection page");
        UiAssertions.text(game.heading(), "Choose a game type", "the game-type selection heading is displayed");
        UiAssertions.texts(game.gameOptions(), new String[]{"Play solo", "Play in a team"}, "both game-type options are displayed");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 4: Авторизации с некорректным паролем и валидный email")
    public void rejectInvalidPassword(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        login().submitCredentials(new Credentials("invalid-password", user.username(), "invalid-password"));
        UiAssertions.visible(login().loginError(), "an authentication error is displayed for an invalid password");
        UiAssertions.url(login().page(), config.game(""), "the user remains on the login page after an invalid password");
        login().openProtectedRoute();
        UiAssertions.url(login().page(), config.game(""), "a protected page remains unavailable after an invalid password");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 5: Авторизации с валидным паролем и невалидным email")
    public void rejectInvalidEmail(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        login().submitCredentials(new Credentials("invalid-email", "invalid@test.com", user.password()));
        UiAssertions.visible(login().loginError(), "an authentication error is displayed for an invalid email");
        UiAssertions.url(login().page(), config.game(""), "the user remains on the login page after an invalid email");
        login().openProtectedRoute();
        UiAssertions.url(login().page(), config.game(""), "a protected page remains unavailable after an invalid email");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 6: Выход из авторизованной сессии")
    public void logoutFromAuthenticatedSession(Credentials user) {
        Pattern loginUrl = Pattern.compile("^" + Pattern.quote(config.game("")) + "(?:\\?.*)?$");
        login().open();
        login().selectLanguage("UK");
        ChooseGameTypePage game = login().login(user);
        game.openLogoutDialog();
        UiAssertions.containsText(game.logoutDialog(), "Ви впевнені що хочете вийти з системи?", "the logout confirmation is displayed");
        LoginPage signedOut = game.confirmLogout();
        UiAssertions.url(signedOut.page(), loginUrl, "the user returns to the login page after confirming logout");
        signedOut.openProtectedRoute();
        UiAssertions.url(signedOut.page(), loginUrl, "a protected page is unavailable after logout");
    }

    @Test(groups = "smoke", description = "Smoke - 7: Открытие страницы регистрации")
    public void openRegistrationPage() {
        login().open();
        login().selectLanguage("UK");
        RegistrationPage registration = login().openRegistration();
        UiAssertions.url(registration.page(), Pattern.compile("^https?://[^/?#]+/uk/signup(?:\\?.*)?$"), "the registration page opens");
        UiAssertions.text(registration.heading(), "Реєстрація", "the registration heading is displayed");
        UiAssertions.count(registration.formControls(), 4, "the registration form has four controls");
    }

    @Test(groups = "smoke", description = "Smoke - 8: Открытие страницы восстановления пароля")
    public void openPasswordRecoveryPage() {
        login().open();
        login().selectLanguage("RU");
        RecoveryPage recovery = login().openRecovery();
        recovery.openPasswordReset();
        UiAssertions.url(recovery.page(), Pattern.compile("^https?://[^/?#]+/ru/request-password-reset(?:\\?.*)?$"), "the password-recovery page opens");
        UiAssertions.text(recovery.heading(), "Запросить сброс пароля", "the password-recovery heading is displayed");
        UiAssertions.count(recovery.formControls(), 2, "the password-recovery form has two controls");
    }

    // BaseTest uses this marker group to restore the protected Google session.
    //noinspection TestNGUndefinedGroups
    @Test(groups = {"smoke", "google"}, description = "Smoke - 9: Авторизация с помощью Google")
    public void loginWithGoogle() {
        ChooseGameTypePage game = login().openAuthenticatedGame();
        UiAssertions.url(game.page(), Pattern.compile("^https?://[^/?#]+/step-one(?:\\?.*)?$"), "Google login opens the game-type selection page");
        UiAssertions.text(game.heading(), "Choose a game type", "the game-type selection heading is displayed after Google login");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 10: Выбор типа игры ROLE в одиночной игре")
    public void selectRoleInSoloGame(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        CreateNewGameSoloPage soloGame = login().login(user).chooseSoloGame();
        soloGame.selectGameType("ROLE");
        UiAssertions.url(soloGame.page(), Pattern.compile("^https?://[^/?#]+/create-game;view=one-player(?:\\?.*)?$"), "the solo-game creation page opens");
        UiAssertions.text(soloGame.selectedButton("ROLE"), "Selected", "ROLE is selected");
        UiAssertions.enabled(soloGame.createButton(), "Create is enabled after selecting ROLE");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 11: Переключение между типами QUEST и ROLE в одиночной игре")
    public void switchQuestAndRoleInSoloGame(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        CreateNewGameSoloPage soloGame = login().login(user).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        soloGame.selectGameType("ROLE");
        soloGame.selectGameType("QUEST");
        UiAssertions.url(soloGame.page(), Pattern.compile("^https?://[^/?#]+/create-game;view=one-player(?:\\?.*)?$"), "the solo-game creation page remains open");
        UiAssertions.text(soloGame.selectedButton("QUEST"), "Selected", "QUEST is selected after switching back");
        UiAssertions.text(soloGame.selectButton("ROLE"), "Select", "ROLE is not selected after switching back to QUEST");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 12: Блокирование создания командной игры без названия")
    public void preventCreatingTeamGameWithoutName(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        CreateNewGamePlayInTeamPage teamGame = login().login(user).chooseTeamGame().selectOrganizer();
        UiAssertions.url(teamGame.page(), Pattern.compile("^https?://[^/?#]+/create-game;view=many-players(?:\\?.*)?$"), "the team-game creation page opens");
        UiAssertions.attribute(teamGame.gameName(), "required", "", "Game name is required");
        UiAssertions.disabled(teamGame.createButton(), "Create is disabled when Game name is empty");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 13: Блокирование создания командной игры с названием из пробелов")
    public void preventCreatingTeamGameWithWhitespaceOnlyName(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        CreateNewGamePlayInTeamPage teamGame = login().login(user).chooseTeamGame().selectOrganizer();
        teamGame.enterGameName("   ");
        UiAssertions.url(teamGame.page(), Pattern.compile("^https?://[^/?#]+/create-game;view=many-players(?:\\?.*)?$"), "the team-game creation page remains open");
        UiAssertions.disabled(teamGame.createButton(), "Create is disabled when Game name contains only spaces");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 14: Создание защищённой командной игры")
    public void createProtectedTeamGame(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        CreateNewGamePlayInTeamPage teamGame = login().login(user).chooseTeamGame().selectOrganizer();
        teamGame.enterGameName("Smoke14-" + UUID.randomUUID().toString().substring(0, 8));
        teamGame.enterSecurityCode("1234");
        teamGame.selectNumberOfPlayers(2);
        UiAssertions.value(teamGame.securityCode(), "1234", "Security code accepts 1234");
        EditingRoomPage gameRoom = teamGame.createGame();
        UiAssertions.url(gameRoom.page(), Pattern.compile("^https?://[^/?#]+/[^?#]*[0-9][^?#]*(?:\\?.*)?$"), "the created room ID is present in the URL");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 15: Удаление только что созданной командной игры")
    public void deleteNewTeamGame(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        CreateNewGamePlayInTeamPage teamGame = login().login(user).chooseTeamGame().selectOrganizer();
        teamGame.enterGameName("Smoke15-" + UUID.randomUUID().toString().substring(0, 8));
        teamGame.enterSecurityCode("1234");
        teamGame.selectNumberOfPlayers(2);
        UiAssertions.value(teamGame.securityCode(), "1234", "Security code accepts 1234");
        EditingRoomPage gameRoom = teamGame.createGame();
        UiAssertions.url(gameRoom.page(), Pattern.compile("^https?://[^/?#]+/[^?#]*[0-9][^?#]*(?:\\?.*)?$"), "the created room ID is present in the URL");
        gameRoom.cancelGame();
        ChooseGameTypePage gameTypes = gameRoom.confirmCancellation();
        UiAssertions.text(gameTypes.heading(), "Choose a game mode", "the game-mode selection page is displayed after deletion");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 16: Валидация обязательного поля Player name при редактировании")
    public void requirePlayerNameWhenEditing(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        CreateNewGamePlayInTeamPage teamGame = login().login(user).chooseTeamGame().selectOrganizer();
        teamGame.enterGameName("Smoke16-" + UUID.randomUUID().toString().substring(0, 8));
        teamGame.enterSecurityCode("1234");
        teamGame.selectNumberOfPlayers(2);
        EditingRoomPage initialEditingRoom = teamGame.createGame();
        UiAssertions.notBlank(initialEditingRoom.playerName(), "Player name is prefilled after creating the room");
        initialEditingRoom.enterPlayerName("Player One");
        WaitingForPlayersPage gameRoom = initialEditingRoom.saveEdits();
        UiAssertions.visible(gameRoom.editDataButton(), "Save completes and the Edit data control is displayed");
        EditingRoomPage editingRoom = gameRoom.openEditData();
        editingRoom.clearPlayerName();
        UiAssertions.disabled(editingRoom.saveButton(), "Save is disabled when Player name is empty");
        UiAssertions.attributeContains(editingRoom.playerNameField(), "class", "mat-form-field-invalid",
                "Player name is highlighted as invalid");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 17: Открытие модального окна Поделиться")
    public void openShareTheGameModal(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        CreateNewGamePlayInTeamPage teamGame = login().login(user).chooseTeamGame().selectOrganizer();
        teamGame.enterGameName("Smoke17-" + UUID.randomUUID().toString().substring(0, 8));
        teamGame.enterSecurityCode("1234");
        teamGame.selectNumberOfPlayers(2);
        EditingRoomPage editingRoom = teamGame.createGame();
        editingRoom.enterPlayerName("Player One");
        WaitingForPlayersPage gameRoom = editingRoom.saveEdits();
        ShareTheGameModal shareModal = gameRoom.openShareTheGame();
        UiAssertions.text(shareModal.title(), "Share the game", "the Share the game modal title is displayed");
        UiAssertions.visible(shareModal.copyButton(), "the Copy button is displayed in the Share the game modal");
        UiAssertions.visible(shareModal.closeButton(), "the Close button is displayed in the Share the game modal");
    }

    @Test(groups = "smoke", dataProvider = "secondaryUser", description = "Smoke - 18: Закрытие модального окна Поделиться кнопкой Закрыть")
    public void closeShareTheGameModal(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        CreateNewGamePlayInTeamPage teamGame = login().login(user).chooseTeamGame().selectOrganizer();
        teamGame.enterGameName("Smoke18-" + UUID.randomUUID().toString().substring(0, 8));
        teamGame.enterSecurityCode("1234");
        teamGame.selectNumberOfPlayers(2);
        EditingRoomPage editingRoom = teamGame.createGame();
        editingRoom.enterPlayerName("Player Two");
        WaitingForPlayersPage gameRoom = editingRoom.saveEdits();
        ShareTheGameModal shareModal = gameRoom.openShareTheGame();
        UiAssertions.visible(shareModal.closeButton(), "the Close button is displayed in the Share the game modal");
        WaitingForPlayersPage waitingForPlayers = shareModal.close();
        UiAssertions.visible(waitingForPlayers.editDataButton(), "the player waiting page is displayed after closing the modal");
    }

    @Test(groups = "smoke", dataProvider = "secondaryUser", description = "Smoke - 19: Вход в защищённую комнату с корректным кодом")
    public void joinProtectedRoomWithCorrectCode(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        JoinTheGamePage games = login().login(user).chooseTeamGame().selectGuest();
        UiAssertions.disabled(games.joinButton(), "Join is disabled until the security code is entered");
        games.enterSecurityCode("1234");
        EditingRoomPage room = games.joinRoom();
        UiAssertions.url(room.page(), Pattern.compile("^https?://[^/?#]+/[^?#]*[0-9][^?#]*(?:\\?.*)?$"),
                "the joined room ID is present in the URL");
    }

    @Test(groups = "smoke", dataProvider = "secondaryUser", description = "Smoke - 20: Вход в защищённую комнату с некорректным кодом")
    public void rejectIncorrectProtectedRoomCode(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        JoinTheGamePage games = login().login(user).chooseTeamGame().selectGuest();
        UiAssertions.disabled(games.joinButton(), "Join is disabled until the security code is entered");
        games.enterSecurityCode("0000");
        games.joinButton().click();
        UiAssertions.visible(games.incorrectPasswordDialog(), "an incorrect-room-password dialog is displayed");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 21: Создание одиночной ROLE комнаты")
    public void createSoloRoleRoom(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        CreateNewGameSoloPage soloGame = login().login(user).chooseSoloGame();
        soloGame.selectGameType("ROLE");
        EditingRoomPage room = soloGame.createGame();
        UiAssertions.url(room.page(), Pattern.compile("^https?://[^/?#]+/[^?#]*[0-9][^?#]*(?:\\?.*)?$"),
                "the created solo ROLE room ID is present in the URL");
        UiAssertions.text(room.heading(), "Editing a room", "the Editing a room page is displayed for ROLE");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 22: Создание одиночной QUEST комнаты")
    public void createSoloQuestRoom(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        CreateNewGameSoloPage soloGame = login().login(user).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        UiAssertions.url(room.page(), Pattern.compile("^https?://[^/?#]+/[^?#]*[0-9][^?#]*(?:\\?.*)?$"),
                "the created solo QUEST room ID is present in the URL");
        UiAssertions.text(room.heading(), "Editing a room", "the Editing a room page is displayed for QUEST");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 23: Открытие страницы «Личный кабинет»")
    public void openPersonalAccount(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        UiAssertions.visible(game.dashboardMenuItem(), "the Dashboard item is displayed in the navigation menu");
        DashboardPage account = game.openDashboard();
        UiAssertions.text(account.heading(), "Dashboard", "the Dashboard page heading is displayed");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 24: Открытие модального окна «Личная реферальная ссылка»")
    public void openPersonalReferralLinkModal(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        PersonalReferralLinkModal referralLink = game.openPersonalReferralLink();
        UiAssertions.text(referralLink.title(), "Personal referral link", "the Personal referral link modal title is displayed");
        UiAssertions.visible(referralLink.internalLink(), "the Internal link field is displayed");
        UiAssertions.visible(referralLink.closeButton(), "the Close button is displayed in the modal");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 25: Закрытие модального окна «Личная реферальная ссылка» с помощью кнопки Закрыть")
    public void closePersonalReferralLinkModal(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        PersonalReferralLinkModal referralLink = game.openPersonalReferralLink();
        ChooseGameTypePage gameTypes = referralLink.close();
        UiAssertions.text(gameTypes.heading(), "Choose a game type", "the game-type selection page remains displayed after closing the modal");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 26: Открытие модального окна «Опросники»")
    public void openQuestionnairesModal(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        QuestionnairesModal questionnaires = game.openQuestionnaires();
        UiAssertions.text(questionnaires.title(), "List of Questionnaires", "the List of Questionnaires modal title is displayed");
        UiAssertions.visible(questionnaires.copyButton(), "a questionnaire copy button is displayed");
        UiAssertions.visible(questionnaires.closeButton(), "the Close button is displayed in the modal");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 27: Закрытие модального окна «Опросники» кнопкой Закрыть")
    public void closeQuestionnairesModal(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        QuestionnairesModal questionnaires = game.openQuestionnaires();
        ChooseGameTypePage gameTypes = questionnaires.close();
        UiAssertions.text(gameTypes.heading(), "Choose a game type", "the game-type selection page remains displayed after closing the modal");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 28: Открытие модального окна «Тарифы»")
    public void openPlansModal(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        PlansModal plans = game.openPlans();
        UiAssertions.text(plans.title(), "Plans", "the Plans modal title is displayed");
        UiAssertions.count(plans.cards(), 4, "four plan cards are displayed");
        UiAssertions.count(plans.chooseButtons(), 4, "each plan card has a Choose button");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 29: Закрытие модального окна «Тарифы» кнопкой Закрыть")
    public void closePlansModal(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        PlansModal plans = game.openPlans();
        ChooseGameTypePage gameTypes = plans.close();
        UiAssertions.text(gameTypes.heading(), "Choose a game type", "the game-type selection page remains displayed after closing the modal");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 30: Открытие модального окна «Успеваемость»")
    public void openProgressModal(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        ProgressModal progress = game.openProgress();
        UiAssertions.text(progress.title(), "Progress", "the Progress modal title is displayed");
        UiAssertions.visible(progress.idColumn(), "the ID progress column is displayed");
        UiAssertions.visible(progress.nameColumn(), "the Name progress column is displayed");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 31: Закрытие модального окна «Успеваемость»")
    public void closeProgressModal(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        ProgressModal progress = game.openProgress();
        ChooseGameTypePage gameTypes = progress.continueToGameTypes();
        UiAssertions.text(gameTypes.heading(), "Choose a game type", "the game-type selection page remains displayed after continuing");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 32: Отображение ожидания хода в одиночной игре")
    public void showWaitingForTurnInSoloGame(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        CreateNewGameSoloPage soloGame = login().login(user).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage editingRoom = soloGame.createGame();
        editingRoom.selectQuest("Nervous system and emotions");
        editingRoom.enterPlayerName("Player One");
        editingRoom.selectDifficultyLevelOne();
        WaitingForPlayersPage waitingForPlayers = editingRoom.saveEdits();
        GameBoardPage gameBoard = waitingForPlayers.startTheGame();
        UiAssertions.visible(gameBoard.waitingForTurn(), "the Waiting for your turn block is displayed");
        UiAssertions.enabled(gameBoard.makeAMoveButton(), "Make a move is enabled for the current player");
        gameBoard.openQuitGame().confirm();
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 33: Открытие модального окна Описание цели на экране игры")
    public void openGoalDescriptionModal(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        CreateNewGameSoloPage soloGame = login().login(user).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage editingRoom = soloGame.createGame();
        editingRoom.selectQuest("Nervous system and emotions");
        editingRoom.enterPlayerName("Player One");
        editingRoom.selectDifficultyLevelOne();
        WaitingForPlayersPage waitingForPlayers = editingRoom.saveEdits();
        GameBoardPage gameBoard = waitingForPlayers.startTheGame();
        GoalDescriptionModal goalDescription = gameBoard.openGoalDescription();
        UiAssertions.text(goalDescription.title(), "Goal description", "the Goal description modal title is displayed");
        UiAssertions.visible(goalDescription.description(), "the goal description text is displayed");
        UiAssertions.visible(goalDescription.gotItButton(), "the Got it button is displayed");
        goalDescription.close().openQuitGame().confirm();
    }

    @Test(groups = "smoke", dataProvider = "secondaryUser", description = "Smoke - 34: Закрытие модального окна Описание цели на экране игры")
    public void closeGoalDescriptionModal(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        CreateNewGameSoloPage soloGame = login().login(user).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage editingRoom = soloGame.createGame();
        editingRoom.selectQuest("Nervous system and emotions");
        editingRoom.enterPlayerName("Player Two");
        editingRoom.selectDifficultyLevelOne();
        WaitingForPlayersPage waitingForPlayers = editingRoom.saveEdits();
        GameBoardPage gameBoard = waitingForPlayers.startTheGame();
        GoalDescriptionModal goalDescription = gameBoard.openGoalDescription();
        GameBoardPage gameAfterClosingModal = goalDescription.close();
        UiAssertions.visible(gameAfterClosingModal.waitingForTurn(), "the game board is displayed after closing the modal");
        UiAssertions.enabled(gameAfterClosingModal.makeAMoveButton(), "Make a move remains enabled after closing the modal");
        gameAfterClosingModal.openQuitGame().confirm();
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 35: Открытие модального окна Выйти из игры на экране игры")
    public void openQuitGameModal(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        CreateNewGameSoloPage soloGame = login().login(user).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage editingRoom = soloGame.createGame();
        editingRoom.selectQuest("Nervous system and emotions");
        editingRoom.enterPlayerName("Player One");
        editingRoom.selectDifficultyLevelOne();
        WaitingForPlayersPage waitingForPlayers = editingRoom.saveEdits();
        GameBoardPage gameBoard = waitingForPlayers.startTheGame();
        QuitGameModal quitGame = gameBoard.openQuitGame();
        UiAssertions.text(quitGame.title(), "Quit Game", "the Quit Game modal title is displayed");
        UiAssertions.visible(quitGame.confirmation(), "the quit-game confirmation is displayed");
        UiAssertions.visible(quitGame.yesButton(), "the Yes button is displayed");
        quitGame.confirm();
    }

    @Test(groups = "smoke", dataProvider = "secondaryUser", description = "Smoke - 36: Закрытие модального окна Выйти из игры на экране игры")
    public void closeQuitGameModal(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        CreateNewGameSoloPage soloGame = login().login(user).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage editingRoom = soloGame.createGame();
        editingRoom.selectQuest("Nervous system and emotions");
        editingRoom.enterPlayerName("Player Two");
        editingRoom.selectDifficultyLevelOne();
        WaitingForPlayersPage waitingForPlayers = editingRoom.saveEdits();
        GameBoardPage gameBoard = waitingForPlayers.startTheGame();
        QuitGameModal quitGame = gameBoard.openQuitGame();
        GameBoardPage gameAfterDeclining = quitGame.decline();
        UiAssertions.visible(gameAfterDeclining.waitingForTurn(), "the game board is displayed after declining to quit");
        UiAssertions.enabled(gameAfterDeclining.makeAMoveButton(), "Make a move remains enabled after declining to quit");
        gameAfterDeclining.openQuitGame().confirm();
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 37: Успешный выход из игры")
    public void quitGame(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        CreateNewGameSoloPage soloGame = login().login(user).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage editingRoom = soloGame.createGame();
        editingRoom.selectQuest("Nervous system and emotions");
        editingRoom.enterPlayerName("Player One");
        editingRoom.selectDifficultyLevelOne();
        WaitingForPlayersPage waitingForPlayers = editingRoom.saveEdits();
        GameBoardPage gameBoard = waitingForPlayers.startTheGame();
        QuitGameModal quitGame = gameBoard.openQuitGame();
        ChooseGameTypePage gameTypes = quitGame.confirm();
        UiAssertions.text(gameTypes.heading(), "Choose a game type", "the game-type selection page opens after quitting the game");
    }

    @Test(groups = "smoke", description = "Smoke - 38: Функциональность иконки показать/скрыть пароль")
    public void togglePasswordVisibility() {
        String password = "Password1!";
        login().open();
        login().selectLanguage("EN");
        login().password().fill(password);
        UiAssertions.attribute(login().password(), "type", "password", "the password is initially hidden");
        login().togglePasswordVisibility();
        UiAssertions.attribute(login().password(), "type", "text", "the password is visible after clicking the icon");
        login().togglePasswordVisibility();
        UiAssertions.attribute(login().password(), "type", "password", "the password is hidden after clicking the icon again");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 39: Закрытие модального окна «Личная реферальная ссылка» с помощью крестика")
    public void closePersonalReferralLinkModalByCross(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        PersonalReferralLinkModal referralLink = game.openPersonalReferralLink();
        ChooseGameTypePage gameTypes = referralLink.close();
        UiAssertions.text(gameTypes.heading(), "Choose a game type", "the game-type selection page remains displayed after closing the modal with the cross");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 40: Отрытие страницы Личный кабинет при нажатии на кнопку Личный кабинет")
    public void openDashboardFromPersonalReferralLinkModal(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        PersonalReferralLinkModal referralLink = game.openPersonalReferralLink();
        DashboardPage dashboard = referralLink.openDashboard();
        UiAssertions.text(dashboard.heading(), "Dashboard", "the Dashboard page opens from the Personal referral link modal");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 41: Закрытие модального окна Опросники с помощью крестика")
    public void closeQuestionnairesModalByCross(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        QuestionnairesModal questionnaires = game.openQuestionnaires();
        ChooseGameTypePage gameTypes = questionnaires.close();
        UiAssertions.text(gameTypes.heading(), "Choose a game type", "the game-type selection page remains displayed after closing the modal with the cross");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 42: Копирование и открытие ссылки опросника «О чём говорит твоё тело?»")
    public void copyAndOpenFirstQuestionnaireLink(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        QuestionnairesModal questionnaires = game.openQuestionnaires();
        String questionnaireUrl = questionnaires.copyFirstQuestionnaireLink();
        assertTrue(URI.create(questionnaireUrl).isAbsolute(), "Expected: the copied questionnaire link is a valid absolute URL. Actual: " + questionnaireUrl + ".");
        QuestionnairePage questionnaire = questionnaires.openCopiedQuestionnaire(questionnaireUrl);
        assertFalse(questionnaire.title().isBlank(), "Expected: the copied questionnaire page loads. Actual: the page title is empty.");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 43: Копирование и открытие ссылки опросника «Куда исчезает твоя энергия?»")
    public void copyAndOpenSecondQuestionnaireLink(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        QuestionnairesModal questionnaires = game.openQuestionnaires();
        String questionnaireUrl = questionnaires.copySecondQuestionnaireLink();
        assertTrue(URI.create(questionnaireUrl).isAbsolute(), "Expected: the copied questionnaire link is a valid absolute URL. Actual: " + questionnaireUrl + ".");
        QuestionnairePage questionnaire = questionnaires.openCopiedQuestionnaire(questionnaireUrl);
        assertFalse(questionnaire.title().isBlank(), "Expected: the copied questionnaire page loads. Actual: the page title is empty.");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 44: Копирование и открытие ссылки опросника «Почему вы просыпаетесь уже с чувством усталости?»")
    public void copyAndOpenThirdQuestionnaireLink(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        QuestionnairesModal questionnaires = game.openQuestionnaires();
        String questionnaireUrl = questionnaires.copyThirdQuestionnaireLink();
        assertTrue(URI.create(questionnaireUrl).isAbsolute(), "Expected: the copied questionnaire link is a valid absolute URL. Actual: " + questionnaireUrl + ".");
        QuestionnairePage questionnaire = questionnaires.openCopiedQuestionnaire(questionnaireUrl);
        assertFalse(questionnaire.title().isBlank(), "Expected: the questionnaire page loads. Actual: the page title is empty.");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 45: Копирование и открытие ссылки опросника «Почему вес растёт, даже если вы едите немного?»")
    public void copyAndOpenFourthQuestionnaireLink(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        QuestionnairesModal questionnaires = game.openQuestionnaires();
        String questionnaireUrl = questionnaires.copyFourthQuestionnaireLink();
        assertTrue(URI.create(questionnaireUrl).isAbsolute(), "Expected: the copied questionnaire link is a valid absolute URL. Actual: " + questionnaireUrl + ".");
        QuestionnairePage questionnaire = questionnaires.openCopiedQuestionnaire(questionnaireUrl);
        assertFalse(questionnaire.title().isBlank(), "Expected: the questionnaire page loads. Actual: the page title is empty.");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 46: Копирование и открытие ссылки опросника «Почему к вечеру живот становится больше, хотя вы не переедаете?»")
    public void copyAndOpenFifthQuestionnaireLink(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        QuestionnairesModal questionnaires = game.openQuestionnaires();
        String questionnaireUrl = questionnaires.copyFifthQuestionnaireLink();
        assertTrue(URI.create(questionnaireUrl).isAbsolute(), "Expected: the copied questionnaire link is a valid absolute URL. Actual: " + questionnaireUrl + ".");
        QuestionnairePage questionnaire = questionnaires.openCopiedQuestionnaire(questionnaireUrl);
        assertFalse(questionnaire.title().isBlank(), "Expected: the questionnaire page loads. Actual: the page title is empty.");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 47: Копирование и открытие ссылки опросника «Почему вы стали забывать простые вещи?»")
    public void copyAndOpenSixthQuestionnaireLink(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        QuestionnairesModal questionnaires = game.openQuestionnaires();
        String questionnaireUrl = questionnaires.copySixthQuestionnaireLink();
        assertTrue(URI.create(questionnaireUrl).isAbsolute(), "Expected: the copied questionnaire link is a valid absolute URL. Actual: " + questionnaireUrl + ".");
        QuestionnairePage questionnaire = questionnaires.openCopiedQuestionnaire(questionnaireUrl);
        assertFalse(questionnaire.title().isBlank(), "Expected: the questionnaire page loads. Actual: the page title is empty.");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 48: Копирование и открытие ссылки опросника «Почему лицо выглядит уставшим даже после отдыха?»")
    public void copyAndOpenSeventhQuestionnaireLink(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        QuestionnairesModal questionnaires = game.openQuestionnaires();
        String questionnaireUrl = questionnaires.copySeventhQuestionnaireLink();
        assertTrue(URI.create(questionnaireUrl).isAbsolute(), "Expected: the copied questionnaire link is a valid absolute URL. Actual: " + questionnaireUrl + ".");
        QuestionnairePage questionnaire = questionnaires.openCopiedQuestionnaire(questionnaireUrl);
        assertFalse(questionnaire.title().isBlank(), "Expected: the questionnaire page loads. Actual: the page title is empty.");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 49: Копирование и открытие внутренней реферальной ссылки")
    public void copyAndOpenInternalReferralLink(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        PersonalReferralLinkModal referralLink = game.openPersonalReferralLink();
        String referralUrl = referralLink.copyInternalReferralLink();
        assertTrue(URI.create(referralUrl).isAbsolute(), "Expected: the copied internal referral link is a valid absolute URL. Actual: " + referralUrl + ".");
        ReferralLinkPage referralPage = referralLink.openCopiedInternalReferralLink(referralUrl);
        assertTrue(referralPage.hasReferralIdentifier(), "Expected: the referral identifier is retained in the opened URL or browser storage. Actual: it is absent.");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 50: Копирование и открытие реферальной ссылки на опросники")
    public void copyAndOpenQuestionnaireReferralLink(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        PersonalReferralLinkModal referralLink = game.openPersonalReferralLink();
        String referralUrl = referralLink.copyQuestionnaireReferralLink();
        assertTrue(URI.create(referralUrl).isAbsolute(), "Expected: the copied questionnaire referral link is a valid absolute URL. Actual: " + referralUrl + ".");
        ReferralLinkPage referralPage = referralLink.openCopiedQuestionnaireReferralLink(referralUrl);
        assertTrue(referralPage.isQuestionnairesPage(), "Expected: the copied referral URL opens the questionnaires page. Actual URL: " + referralPage.currentUrl() + ".");
        assertTrue(referralPage.hasReferralIdentifier(), "Expected: the referral identifier is retained in the opened URL or browser storage. Actual: it is absent.");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 51: Переход к списку опросников из раздела «Личная реферальная ссылка»")
    public void openQuestionnairesFromPersonalReferralLink(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        PersonalReferralLinkModal referralLink = game.openPersonalReferralLink();
        QuestionnairesModal questionnaires = referralLink.openQuestionnaires();
        UiAssertions.text(questionnaires.title(), "List of Questionnaires", "the list of questionnaires opens from the Personal referral link modal");
        UiAssertions.visible(questionnaires.copyButton(), "the available questionnaires are displayed");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 52: Закрытие модального окна «Тарифы» иконкой крестик")
    public void closePlansModalByCross(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        PlansModal plans = game.openPlans();
        ChooseGameTypePage gameTypes = plans.closeByCross();
        UiAssertions.text(gameTypes.heading(), "Choose a game type", "the game-type selection page remains displayed after closing Plans with the cross");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 53: Прокрутка списка возможностей тарифа Free до пункта «Управление игроками»")
    public void scrollFreePlanToPlayerManagement(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        PlansModal plans = game.openPlans();
        UiAssertions.visible(plans.planTitle("Free"), "the Free plan is displayed");
        plans.scrollPlanToPlayerManagement("Free");
        UiAssertions.text(plans.playerManagementFeature("Free"), "Player management", "the Player management feature is fully visible after scrolling the Free plan");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 54: Прокрутка списка возможностей тарифа Starter до пункта «Управление игроками»")
    public void scrollStarterPlanToPlayerManagement(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        PlansModal plans = game.openPlans();
        UiAssertions.visible(plans.planTitle("Starter"), "the Starter plan is displayed");
        plans.scrollPlanToPlayerManagement("Starter");
        UiAssertions.text(plans.playerManagementFeature("Starter"), "Player management", "the Player management feature is fully visible after scrolling the Starter plan");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 55: Прокрутка списка возможностей тарифа Business до пункта «Управление игроками»")
    public void scrollBusinessPlanToPlayerManagement(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        PlansModal plans = game.openPlans();
        UiAssertions.visible(plans.planTitle("Business"), "the Business plan is displayed");
        plans.scrollPlanToPlayerManagement("Business");
        UiAssertions.text(plans.playerManagementFeature("Business"), "Player management", "the Player management feature is fully visible after scrolling the Business plan");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 56: Прокрутка списка возможностей тарифа Ultimate до пункта «Управление игроками»")
    public void scrollUltimatePlanToPlayerManagement(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        PlansModal plans = game.openPlans();
        UiAssertions.visible(plans.planTitle("Ultimate"), "the Ultimate plan is displayed");
        plans.scrollPlanToPlayerManagement("Ultimate");
        UiAssertions.text(plans.playerManagementFeature("Ultimate"), "Player management", "the Player management feature is fully visible after scrolling the Ultimate plan");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 57: Переход в раздел «Успешность» и продолжение работы")
    public void openProgressAndContinue(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        game.openNavigationMenu();
        ProgressModal progress = game.openProgress();
        UiAssertions.text(progress.title(), "Progress", "the Progress information window is displayed");
        ChooseGameTypePage gameTypes = progress.continueToGameTypes();
        UiAssertions.text(gameTypes.heading(), "Choose a game type", "the Progress information window closes after continuing");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 58: Открытие информационного виджета MLM-экосистемы")
    public void openMlmEcosystemWidget(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        MlmEcosystemWidget widget = game.openMlmEcosystemWidget();
        UiAssertions.containsText(widget.information(), "registration", "the MLM ecosystem information widget contains registration information");
        UiAssertions.visible(widget.externalLink(), "the external ecosystem link is displayed in the widget");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 59: Закрытие информационного виджета MLM-экосистемы")
    public void closeMlmEcosystemWidget(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        MlmEcosystemWidget widget = game.openMlmEcosystemWidget();
        widget.close();
        assertFalse(widget.information().isVisible(), "Expected: the MLM ecosystem information widget is closed. Actual: it remains visible.");
        UiAssertions.visible(widget.openButton(), "the green button to reopen the MLM ecosystem widget remains available");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 60: Переход по ссылке «MLM ecosystem» из информационного виджета")
    public void openMlmEcosystemFromWidget(Credentials user) {
        login().open();
        login().selectLanguage("EN");
        ChooseGameTypePage game = login().login(user);
        MlmEcosystemWidget widget = game.openMlmEcosystemWidget();
        MlmEcosystemLandingPage landing = widget.openMlmEcosystem();
        assertTrue(Pattern.compile("^https://nutrimind\\.game\\.nbt\\.expert/(?:en/main\\.html)?(?:\\?.*)?$").matcher(landing.currentUrl()).matches(),
                "Expected: the MLM ecosystem link opens the NutriMind landing page in a new tab. Actual URL: " + landing.currentUrl() + ".");
        UiAssertions.visible(landing.documentBody(), "the NutriMind landing page loads in the new tab");
    }

}
