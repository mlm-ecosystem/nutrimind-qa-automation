package expert.nbt.nutrimind.tests.game;

import expert.nbt.nutrimind.tests.BaseTest;

import expert.nbt.nutrimind.pages.game.ChooseGameTypePage;
import expert.nbt.nutrimind.pages.game.ChooseGameModePage;
import expert.nbt.nutrimind.pages.game.CreateNewGamePlayInTeamPage;
import expert.nbt.nutrimind.pages.game.EditingRoomPage;
import expert.nbt.nutrimind.pages.game.JoinTheGamePage;
import expert.nbt.nutrimind.pages.game.ProtectedRoomScenario;
import expert.nbt.nutrimind.pages.game.ShareTheGameModal;
import expert.nbt.nutrimind.pages.game.WaitingForPlayersPage;

import expert.nbt.nutrimind.config.Credentials;
import expert.nbt.nutrimind.i18n.Language;
import expert.nbt.nutrimind.support.UiAssertions;
import io.qameta.allure.*;
import java.util.UUID;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

@Epic("NutriMind")
@Feature("Smoke")
@Severity(SeverityLevel.CRITICAL)
public final class TeamGameTest extends BaseTest {


    @DataProvider(name = "primaryAndSecondary")
    public Object[][] primaryAndSecondary() {
        return new Object[][]{{Credentials.role("primary"), Credentials.role("secondary")}};
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 12: Блокирование создания командной игры без названия")
    public void preventCreatingTeamGameWithoutName(Credentials user) {
        CreateNewGamePlayInTeamPage teamGame = openAuthenticatedGame(user, Language.EN).chooseTeamGame().selectOrganizer();
        UiAssertions.urlAllowingQuery(teamGame.page(), config.game("create-game;view=many-players"), "the team-game creation page opens");
        UiAssertions.attribute(teamGame.gameName(), "required", "", "Game name is required");
        UiAssertions.disabled(teamGame.createButton(), "Create is disabled when Game name is empty");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 13: Блокирование создания командной игры с названием из пробелов")
    public void preventCreatingTeamGameWithWhitespaceOnlyName(Credentials user) {
        CreateNewGamePlayInTeamPage teamGame = openAuthenticatedGame(user, Language.EN).chooseTeamGame().selectOrganizer();
        teamGame.enterGameName("   ");
        UiAssertions.urlAllowingQuery(teamGame.page(), config.game("create-game;view=many-players"), "the team-game creation page remains open");
        UiAssertions.disabled(teamGame.createButton(), "Create is disabled when Game name contains only spaces");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 14: Создание защищённой командной игры")
    public void createProtectedTeamGame(Credentials user) {
        CreateNewGamePlayInTeamPage teamGame = openAuthenticatedGame(user, Language.EN).chooseTeamGame().selectOrganizer();
        teamGame.enterGameName("Smoke14-" + UUID.randomUUID().toString().substring(0, 8));
        teamGame.enterSecurityCode("1234");
        teamGame.selectNumberOfPlayers(2);
        UiAssertions.value(teamGame.securityCode(), "1234", "Security code accepts 1234");
        EditingRoomPage gameRoom = teamGame.createGame();
        UiAssertions.urlWithRoomId(gameRoom.page(), config.game(""), "the created room ID is present in the URL");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 15: Удаление только что созданной командной игры")
    public void deleteNewTeamGame(Credentials user) {
        CreateNewGamePlayInTeamPage teamGame = openAuthenticatedGame(user, Language.EN).chooseTeamGame().selectOrganizer();
        teamGame.enterGameName("Smoke15-" + UUID.randomUUID().toString().substring(0, 8));
        teamGame.enterSecurityCode("1234");
        teamGame.selectNumberOfPlayers(2);
        UiAssertions.value(teamGame.securityCode(), "1234", "Security code accepts 1234");
        EditingRoomPage gameRoom = teamGame.createGame();
        UiAssertions.urlWithRoomId(gameRoom.page(), config.game(""), "the created room ID is present in the URL");
        gameRoom.cancelGame();
        ChooseGameModePage gameTypes = gameRoom.confirmCancellation();
        UiAssertions.text(gameTypes.heading(), "Choose a game mode", "the game-mode selection page is displayed after deletion");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 16: Валидация обязательного поля Player name при редактировании")
    public void requirePlayerNameWhenEditing(Credentials user) {
        CreateNewGamePlayInTeamPage teamGame = openAuthenticatedGame(user, Language.EN).chooseTeamGame().selectOrganizer();
        teamGame.enterGameName("Smoke16-" + UUID.randomUUID().toString().substring(0, 8));
        teamGame.enterSecurityCode("1234");
        teamGame.selectNumberOfPlayers(2);
        EditingRoomPage initialEditingRoom = teamGame.createGame();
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
        CreateNewGamePlayInTeamPage teamGame = openAuthenticatedGame(user, Language.EN).chooseTeamGame().selectOrganizer();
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
        CreateNewGamePlayInTeamPage teamGame = openAuthenticatedGame(user, Language.EN).chooseTeamGame().selectOrganizer();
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

    @Test(groups = "smoke", dataProvider = "primaryAndSecondary", description = "Smoke - 19: Вход в защищённую комнату с корректным кодом")
    public void joinProtectedRoomWithCorrectCode(Credentials owner, Credentials guest) {
        ProtectedRoomScenario scenario = protectedRoomScenario(Language.EN);
        scenario.createRoomAs(owner, "Smoke19-" + UUID.randomUUID().toString().substring(0, 8), "1234");
        JoinTheGamePage games = scenario.openAsGuest(guest);
        UiAssertions.disabled(games.joinButton(scenario.roomName()), "Join is disabled until the security code is entered");
        games.enterSecurityCode(scenario.roomName(), scenario.roomCode());
        EditingRoomPage room = games.joinRoom(scenario.roomName());
        UiAssertions.urlWithRoomId(room.page(), config.game(""), "the joined room ID is present in the URL");
    }

    @Test(groups = "smoke", dataProvider = "primaryAndSecondary", description = "Smoke - 20: Вход в защищённую комнату с некорректным кодом")
    public void rejectIncorrectProtectedRoomCode(Credentials owner, Credentials guest) {
        ProtectedRoomScenario scenario = protectedRoomScenario(Language.EN);
        scenario.createRoomAs(owner, "Smoke20-" + UUID.randomUUID().toString().substring(0, 8), "1234");
        JoinTheGamePage games = scenario.openAsGuest(guest);
        UiAssertions.disabled(games.joinButton(scenario.roomName()), "Join is disabled until the security code is entered");
        games.enterSecurityCode(scenario.roomName(), scenario.incorrectCode());
        games.joinButton(scenario.roomName()).click();
        UiAssertions.visible(games.incorrectPasswordDialog(), "an incorrect-room-password dialog is displayed");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 62: Возврат на страницу выбора режима игры из командной игры")
    public void returnFromTeamGameToGameTypeSelection(Credentials user) {
        ChooseGameTypePage gameTypes = openAuthenticatedGame(user, Language.EN);
        UiAssertions.visible(gameTypes.gameOption("app.stenOne.txtOnOnesOwn"), "Play solo is displayed");
        UiAssertions.visible(gameTypes.gameOption("app.stenOne.txtTeams"), "Play in a team is displayed");
        CreateNewGamePlayInTeamPage teamGame = gameTypes.chooseTeamGame();
        UiAssertions.visible(teamGame.organizerOption(), "Organizer is displayed");
        UiAssertions.visible(teamGame.guestOption(), "Guest is displayed");
        ChooseGameTypePage returned = teamGame.goBack();
        UiAssertions.visible(returned.gameOption("app.stenOne.txtOnOnesOwn"), "Play solo is displayed after returning");
        UiAssertions.visible(returned.gameOption("app.stenOne.txtTeams"), "Play in a team is displayed after returning");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 95: Отображение ошибки при создании командной игры с названием длиннее 90 символов")
    public void rejectTeamGameNameLongerThanNinetyCharacters(Credentials user) {
        CreateNewGamePlayInTeamPage teamGame = openAuthenticatedGame(user, Language.EN)
                .chooseTeamGame().selectOrganizer();
        teamGame.enterGameNameLongerThanLimit();
        teamGame.submitCreate();
        UiAssertions.visible(teamGame.creationError(),
                "an error is displayed when the game name exceeds 90 characters");
        UiAssertions.urlAllowingQuery(teamGame.page(), config.game("create-game;view=many-players"),
                "the user remains on the team-game creation page");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 96: Выбор количества игроков от 2 до 6 и обратно при создании командной игры")
    public void selectTeamGamePlayerCountInBothDirections(Credentials user) {
        CreateNewGamePlayInTeamPage teamGame = openAuthenticatedGame(user, Language.EN)
                .chooseTeamGame().selectOrganizer();
        teamGame.selectNumberOfPlayers(2);
        teamGame.selectNumberOfPlayers(3);
        teamGame.selectNumberOfPlayers(4);
        teamGame.selectNumberOfPlayers(5);
        teamGame.selectNumberOfPlayers(6);
        UiAssertions.visible(teamGame.selectedNumberOfPlayers(6),
                "six players are selected after increasing the count");
        teamGame.selectNumberOfPlayers(6);
        teamGame.selectNumberOfPlayers(5);
        teamGame.selectNumberOfPlayers(4);
        teamGame.selectNumberOfPlayers(3);
        teamGame.selectNumberOfPlayers(2);
        UiAssertions.visible(teamGame.selectedNumberOfPlayers(2),
                "two players are selected after decreasing the count");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 97: Закрытие окна «Поделиться игрой» нажатием на крестик")
    public void closeShareTheGameModalWithX(Credentials user) {
        CreateNewGamePlayInTeamPage teamGame = openAuthenticatedGame(user, Language.EN)
                .chooseTeamGame().selectOrganizer();
        String roomName = teamGame.enterUniqueSmoke97GameName();
        UiAssertions.value(teamGame.securityCode(), "", "the security code is empty");
        teamGame.selectNumberOfPlayers(2);
        EditingRoomPage editingRoom = teamGame.createGame();
        editingRoom.enterPlayerName("Player One");
        WaitingForPlayersPage room = editingRoom.saveEdits();
        ShareTheGameModal shareModal = room.openShareTheGame();
        UiAssertions.visible(shareModal.title(), "the Share the game modal opens");
        WaitingForPlayersPage roomAfterClosing = shareModal.closeWithX();
        UiAssertions.visible(roomAfterClosing.roomName(roomName),
                "the same room remains open after closing the dialog");
    }

    @Test(groups = "smoke", dataProvider = "primaryAndSecondary", description = "Smoke - 98: Переход по ссылке-приглашению в командную игру с авторизацией")
    public void openTeamGameInvitationAsAuthenticatedPlayer(Credentials owner, Credentials player) {
        ProtectedRoomScenario scenario = protectedRoomScenario(Language.EN);
        scenario.createUnprotectedRoomAndCopyInvitation(owner);
        EditingRoomPage playerRoom = scenario.openInvitationAsAuthenticatedPlayer(player);
        UiAssertions.visible(playerRoom.heading(), "the authenticated player opens the Editing a room screen");
        org.testng.Assert.assertTrue(scenario.authenticatedPlayerOpenedCreatedRoom(playerRoom),
                "the authenticated player opened the room created by the organizer");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 99: Недоступность кнопки «Начать игру» до подключения второго игрока")
    public void preventStartingTeamGameBeforeSecondPlayerJoins(Credentials user) {
        CreateNewGamePlayInTeamPage teamGame = openAuthenticatedGame(user, Language.EN)
                .chooseTeamGame().selectOrganizer();
        String roomName = teamGame.enterUniqueGameName("Кейс 99");
        UiAssertions.value(teamGame.securityCode(), "", "the security code is empty");
        teamGame.selectNumberOfPlayers(2);
        EditingRoomPage editingRoom = teamGame.createGame();
        editingRoom.enterPlayerName("Player One");
        WaitingForPlayersPage room = editingRoom.saveEdits();
        UiAssertions.visible(room.roomName(roomName), "the two-player room opens with the requested name");
        UiAssertions.disabled(room.startTheGameButton(),
                "Start the game is disabled until the second player joins");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 100: Отображение количества игроков в комнате на 2 игрока")
    public void showOneOfTwoPlayersInTeamRoom(Credentials user) {
        CreateNewGamePlayInTeamPage teamGame = openAuthenticatedGame(user, Language.EN)
                .chooseTeamGame().selectOrganizer();
        String roomName = teamGame.enterUniqueGameName("Кейс 100");
        UiAssertions.value(teamGame.securityCode(), "", "the security code is empty");
        teamGame.selectNumberOfPlayers(2);
        EditingRoomPage editingRoom = teamGame.createGame();
        editingRoom.enterPlayerName("Player One");
        WaitingForPlayersPage room = editingRoom.saveEdits();
        UiAssertions.visible(room.roomName(roomName), "the two-player room opens with the requested name");
        UiAssertions.visible(room.roomOccupancy(1, 2, Language.EN),
                "Now in the room: 1/2 is displayed for the organizer");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 101: Отображение количества игроков в комнате на 3 игрока")
    public void showOneOfThreePlayersInTeamRoom(Credentials user) {
        CreateNewGamePlayInTeamPage teamGame = openAuthenticatedGame(user, Language.EN)
                .chooseTeamGame().selectOrganizer();
        String roomName = teamGame.enterUniqueGameName("Кейс 101");
        UiAssertions.value(teamGame.securityCode(), "", "the security code is empty");
        teamGame.selectNumberOfPlayers(3);
        EditingRoomPage editingRoom = teamGame.createGame();
        editingRoom.enterPlayerName("Player One");
        WaitingForPlayersPage room = editingRoom.saveEdits();
        UiAssertions.visible(room.roomName(roomName), "the three-player room opens with the requested name");
        UiAssertions.visible(room.roomOccupancy(1, 3, Language.EN),
                "Now in the room: 1/3 is displayed for the organizer");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 102: Отображение количества игроков в комнате на 4 игрока")
    public void showOneOfFourPlayersInTeamRoom(Credentials user) {
        CreateNewGamePlayInTeamPage teamGame = openAuthenticatedGame(user, Language.EN)
                .chooseTeamGame().selectOrganizer();
        String roomName = teamGame.enterUniqueGameName("Кейс 102");
        UiAssertions.value(teamGame.securityCode(), "", "the security code is empty");
        teamGame.selectNumberOfPlayers(4);
        EditingRoomPage editingRoom = teamGame.createGame();
        editingRoom.enterPlayerName("Player One");
        WaitingForPlayersPage room = editingRoom.saveEdits();
        UiAssertions.visible(room.roomName(roomName), "the four-player room opens with the requested name");
        UiAssertions.visible(room.roomOccupancy(1, 4, Language.EN),
                "Now in the room: 1/4 is displayed for the organizer");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 103: Отображение количества игроков в комнате на 5 игроков")
    public void showOneOfFivePlayersInTeamRoom(Credentials user) {
        CreateNewGamePlayInTeamPage teamGame = openAuthenticatedGame(user, Language.EN)
                .chooseTeamGame().selectOrganizer();
        String roomName = teamGame.enterUniqueGameName("Кейс 103");
        UiAssertions.value(teamGame.securityCode(), "", "the security code is empty");
        teamGame.selectNumberOfPlayers(5);
        EditingRoomPage editingRoom = teamGame.createGame();
        editingRoom.enterPlayerName("Player One");
        WaitingForPlayersPage room = editingRoom.saveEdits();
        UiAssertions.visible(room.roomName(roomName), "the five-player room opens with the requested name");
        UiAssertions.visible(room.roomOccupancy(1, 5, Language.EN),
                "Now in the room: 1/5 is displayed for the organizer");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 104: Отображение количества игроков в комнате на 6 игроков")
    public void showOneOfSixPlayersInTeamRoom(Credentials user) {
        CreateNewGamePlayInTeamPage teamGame = openAuthenticatedGame(user, Language.EN)
                .chooseTeamGame().selectOrganizer();
        String roomName = teamGame.enterUniqueGameName("Кейс 104");
        UiAssertions.value(teamGame.securityCode(), "", "the security code is empty");
        teamGame.selectNumberOfPlayers(6);
        EditingRoomPage editingRoom = teamGame.createGame();
        editingRoom.enterPlayerName("Player One");
        WaitingForPlayersPage room = editingRoom.saveEdits();
        UiAssertions.visible(room.roomName(roomName), "the six-player room opens with the requested name");
        UiAssertions.visible(room.roomOccupancy(1, 6, Language.EN),
                "Now in the room: 1/6 is displayed for the organizer");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 105: Отображение игры со статусом «Игра уже началась» в списке игр")
    public void cannotJoinAlreadyStartedGame(Credentials user) {
        JoinTheGamePage games = openAuthenticatedGame(user, Language.EN).chooseTeamGame().selectGuest();
        UiAssertions.visible(games.startedGameStatus(), "the list shows Game Has Already Started");
        UiAssertions.disabled(games.startedGameJoinButton(), "Join is disabled for the started game");
        games.attemptToJoinStartedGame();
        UiAssertions.disabled(games.startedGameJoinButton(), "Join remains disabled after the click");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 106: Поиск игры по названию, отсутствующему в списке")
    public void searchForNonexistentGame(Credentials user) {
        JoinTheGamePage games = openAuthenticatedGame(user, Language.EN).chooseTeamGame().selectGuest();
        UiAssertions.visible(games.firstVisibleGameCard(), "the guest sees the game list before searching");
        games.searchForGame("Тестовая игра поиск 106");
        UiAssertions.visible(games.noSearchResults(), "the game search shows No results found");
        UiAssertions.count(games.visibleGameCards(), 0, "no games are displayed for the absent name");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 107: Поиск игры по названию, присутствующему в списке")
    public void searchForExistingGame(Credentials user) {
        JoinTheGamePage games = openAuthenticatedGame(user, Language.EN).chooseTeamGame().selectGuest();
        UiAssertions.visible(games.firstVisibleGameCard(), "the guest sees the game list before searching");
        games.scrollToEndOfGameList();
        games.scrollToStartOfGameList();
        String gameName = games.firstGameName();
        games.searchForGame(gameName);
        UiAssertions.visible(games.gameCardWithName(gameName), "the results include the first game's full name");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 108: Сброс поиска после запроса без совпадений")
    public void resetGameSearchAfterNoResults(Credentials user) {
        JoinTheGamePage games = openAuthenticatedGame(user, Language.EN).chooseTeamGame().selectGuest();
        UiAssertions.visible(games.firstVisibleGameCard(), "the guest sees the game list before searching");
        games.searchForGame("Тестовая игра поиск 108");
        UiAssertions.visible(games.noSearchResults(), "the game search shows No results found");
        UiAssertions.visible(games.resetSearchButton(), "Reset is available when no games match");
        games.resetSearch();
        UiAssertions.value(games.gameSearchField(), "", "Reset clears the game search field");
        UiAssertions.hidden(games.noSearchResults(), "the No results found message disappears");
        UiAssertions.visible(games.firstVisibleGameCard(), "Reset restores the game list");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 109: Сброс поиска после запроса без совпадений нажатием на крестик")
    public void clearGameSearchWithCrossAfterNoResults(Credentials user) {
        JoinTheGamePage games = openAuthenticatedGame(user, Language.EN).chooseTeamGame().selectGuest();
        UiAssertions.visible(games.firstVisibleGameCard(), "the guest sees the game list before searching");
        games.searchForGame("Тестовая игра поиск 109");
        UiAssertions.visible(games.noSearchResults(), "the game search shows No results found");
        UiAssertions.visible(games.resetSearchButton(), "Reset is visible when no games match");
        games.clearSearchWithCross();
        UiAssertions.value(games.gameSearchField(), "", "the cross clears the game search field");
        UiAssertions.hidden(games.noSearchResults(), "the No results found message disappears");
        UiAssertions.visible(games.firstVisibleGameCard(), "the game list returns after clearing the search");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 110: Восстановление списка игр после очистки поискового запроса")
    public void clearGameSearchWithKeyboardAfterNoResults(Credentials user) {
        JoinTheGamePage games = openAuthenticatedGame(user, Language.EN).chooseTeamGame().selectGuest();
        UiAssertions.visible(games.firstVisibleGameCard(), "the guest sees the game list before searching");
        games.searchForGame("Тестовая игра поиск 110");
        UiAssertions.visible(games.noSearchResults(), "the game search shows No results found");
        UiAssertions.visible(games.resetSearchButton(), "Reset is visible when no games match");
        games.clearSearchWithKeyboard();
        UiAssertions.value(games.gameSearchField(), "", "deleting the selected text clears the game search field");
        UiAssertions.hidden(games.noSearchResults(), "the No results found message disappears");
        UiAssertions.visible(games.firstVisibleGameCard(), "the game list returns after clearing the search");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 111: Возврат со страницы подключения к выбору режима командной игры")
    public void returnFromJoinGameToTeamModeSelection(Credentials user) {
        JoinTheGamePage games = openAuthenticatedGame(user, Language.EN).chooseTeamGame().selectGuest();
        UiAssertions.visible(games.heading(), "Join the game opens for the guest");
        CreateNewGamePlayInTeamPage teamGame = games.goBack();
        UiAssertions.visible(teamGame.gameModeHeading(), "Back opens Choose a game mode");
        UiAssertions.visible(teamGame.organizerOption(), "Organizer is displayed after returning");
        UiAssertions.visible(teamGame.guestOption(), "Guest is displayed after returning");
    }
}
