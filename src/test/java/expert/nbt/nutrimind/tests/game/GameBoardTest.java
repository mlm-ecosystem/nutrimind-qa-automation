package expert.nbt.nutrimind.tests.game;

import expert.nbt.nutrimind.tests.BaseTest;

import expert.nbt.nutrimind.pages.game.ChooseGameTypePage;
import expert.nbt.nutrimind.pages.game.CreateNewGameSoloPage;
import expert.nbt.nutrimind.pages.game.EditingRoomPage;
import expert.nbt.nutrimind.pages.game.GameBoardPage;
import expert.nbt.nutrimind.pages.game.GoalDescriptionModal;
import expert.nbt.nutrimind.pages.game.QuitGameModal;
import expert.nbt.nutrimind.pages.game.WaitingForPlayersPage;

import expert.nbt.nutrimind.config.Credentials;
import expert.nbt.nutrimind.i18n.Language;
import expert.nbt.nutrimind.support.UiAssertions;
import io.qameta.allure.*;
import org.testng.annotations.Test;

@Epic("NutriMind")
@Feature("Smoke")
@Severity(SeverityLevel.CRITICAL)
public final class GameBoardTest extends BaseTest {

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 32: Отображение ожидания хода в одиночной игре")
    public void showWaitingForTurnInSoloGame(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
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
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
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

    @Test(groups = "smoke", dataProvider = "secondaryUser", description = "Smoke - 34: Закрытие модального окна Описание цели на экране игры с помощью кнопки Понятно")
    public void closeGoalDescriptionModal(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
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
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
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
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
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
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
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

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 92: Закрытие модального окна Описание цели на экране игры с помощью крестика")
    public void closeGoalDescriptionModalWithCloseIcon(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage editingRoom = soloGame.createGame();
        editingRoom.selectQuest("Stress and adaptation");
        editingRoom.enterPlayerName("Player One");
        editingRoom.selectDifficultyLevelOne();
        WaitingForPlayersPage waitingForPlayers = editingRoom.saveEdits();
        GoalDescriptionModal goalDescription = waitingForPlayers.openGoalDescription();
        WaitingForPlayersPage preparingAfterClosingModal = goalDescription.closeWithXToPreparingGame();
        UiAssertions.visible(preparingAfterClosingModal.preparingDescription(),
                "the Preparing for the game screen is displayed after closing the modal");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 93: Закрытие модального окна Описание цели на экране игры с помощью кнопки Понятно")
    public void closeGoalDescriptionModalWithGotItOnPreparingScreen(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage editingRoom = soloGame.createGame();
        editingRoom.selectQuest("Stress and adaptation");
        editingRoom.enterPlayerName("Player One");
        editingRoom.selectDifficultyLevelOne();
        WaitingForPlayersPage waitingForPlayers = editingRoom.saveEdits();
        GoalDescriptionModal goalDescription = waitingForPlayers.openGoalDescription();
        WaitingForPlayersPage preparingAfterClosingModal = goalDescription.closeWithGotItToPreparingGame();
        UiAssertions.visible(preparingAfterClosingModal.preparingDescription(),
                "the Preparing for the game screen is displayed after closing the modal");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 94: Отображение модального окна Описание цели")
    public void openGoalDescriptionModalOnPreparingScreen(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage editingRoom = soloGame.createGame();
        editingRoom.selectQuest("Stress and adaptation");
        editingRoom.enterPlayerName("Player One");
        editingRoom.selectDifficultyLevelOne();
        WaitingForPlayersPage waitingForPlayers = editingRoom.saveEdits();
        GoalDescriptionModal goalDescription = waitingForPlayers.openGoalDescription();
        UiAssertions.text(goalDescription.title(), "Goal description",
                "the Goal description modal title is displayed");
        UiAssertions.visible(goalDescription.description(),
                "the goal description subtitle is displayed");
        UiAssertions.visible(goalDescription.gotItButton(), "the Got it button is displayed");
        UiAssertions.visible(goalDescription.closeButton(), "the close button is displayed");
        goalDescription.closeWithGotItToPreparingGame();
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 114: Закрытие окна «Описание цели» на экране игры с помощью крестика")
    public void closeGoalDescriptionWithXOnGameBoard(Credentials user) {
        GameBoardPage board = startSoloQuestViaApi(user, 115, 15); // Stress and adaptation
        GoalDescriptionModal goal = board.openGoalDescription();
        UiAssertions.text(goal.title(), "Goal description", "the Goal description dialog opens");
        GameBoardPage resumedBoard = goal.closeWithX();
        UiAssertions.hidden(goal.title(), "the Goal description dialog closes after clicking X");
        UiAssertions.visible(resumedBoard.waitingForTurn(), "the game board is displayed after closing the dialog");
    }
}
