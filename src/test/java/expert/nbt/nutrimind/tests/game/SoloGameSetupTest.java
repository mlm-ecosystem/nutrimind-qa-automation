package expert.nbt.nutrimind.tests.game;

import expert.nbt.nutrimind.tests.BaseTest;

import expert.nbt.nutrimind.pages.game.CreateNewGameSoloPage;
import expert.nbt.nutrimind.pages.game.EditingRoomPage;
import expert.nbt.nutrimind.pages.game.ChooseGameTypePage;

import expert.nbt.nutrimind.config.Credentials;
import expert.nbt.nutrimind.i18n.Language;
import expert.nbt.nutrimind.support.UiAssertions;
import io.qameta.allure.*;
import org.testng.annotations.Test;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.testng.Assert.assertNotEquals;

@Epic("NutriMind")
@Feature("Smoke")
@Severity(SeverityLevel.CRITICAL)
public final class SoloGameSetupTest extends BaseTest {


    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 10: Выбор типа игры ROLE в одиночной игре")
    public void selectRoleInSoloGame(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("ROLE");
        UiAssertions.urlAllowingQuery(soloGame.page(), config.game("create-game;view=one-player"), "the solo-game creation page opens");
        UiAssertions.text(soloGame.selectedButton("ROLE"), "Selected", "ROLE is selected");
        UiAssertions.enabled(soloGame.createButton(), "Create is enabled after selecting ROLE");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 11: Переключение между типами QUEST и ROLE в одиночной игре")
    public void switchQuestAndRoleInSoloGame(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        soloGame.selectGameType("ROLE");
        soloGame.selectGameType("QUEST");
        UiAssertions.urlAllowingQuery(soloGame.page(), config.game("create-game;view=one-player"), "the solo-game creation page remains open");
        UiAssertions.text(soloGame.selectedButton("QUEST"), "Selected", "QUEST is selected after switching back");
        UiAssertions.text(soloGame.selectButton("ROLE"), "Select", "ROLE is not selected after switching back to QUEST");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 21: Создание одиночной ROLE комнаты")
    public void createSoloRoleRoom(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("ROLE");
        EditingRoomPage room = soloGame.createGame();
        UiAssertions.urlWithRoomId(room.page(), config.game(""), "the created solo ROLE room ID is present in the URL");
        UiAssertions.text(room.heading(), "Editing a room", "the Editing a room page is displayed for ROLE");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 22: Создание одиночной QUEST комнаты")
    public void createSoloQuestRoom(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        UiAssertions.urlWithRoomId(room.page(), config.game(""), "the created solo QUEST room ID is present in the URL");
        UiAssertions.text(room.heading(), "Editing a room", "the Editing a room page is displayed for QUEST");
    }
    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 61: Возврат на страницу выбора режима игры из одиночной игры")
    public void returnFromSoloGameToGameTypeSelection(Credentials user) {
        ChooseGameTypePage gameTypes = openAuthenticatedGame(user, Language.EN);
        UiAssertions.visible(gameTypes.gameOption("app.stenOne.txtOnOnesOwn"), "Play solo is displayed");
        UiAssertions.visible(gameTypes.gameOption("app.stenOne.txtTeams"), "Play in a team is displayed");
        CreateNewGameSoloPage soloGame = gameTypes.chooseSoloGame();
        UiAssertions.visible(soloGame.selectButton("QUEST"), "QUEST is displayed");
        UiAssertions.visible(soloGame.selectButton("ROLE"), "ROLE is displayed");
        UiAssertions.disabled(soloGame.createButton(), "Create is disabled before choosing a game type");
        ChooseGameTypePage returned = soloGame.goBack();
        UiAssertions.visible(returned.gameOption("app.stenOne.txtOnOnesOwn"), "Play solo is displayed after returning");
        UiAssertions.visible(returned.gameOption("app.stenOne.txtTeams"), "Play in a team is displayed after returning");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 63: Выбор и изменение пола игрока в одиночной игре типа «Квест»")
    public void changePlayerGenderInSoloQuest(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        UiAssertions.visible(room.playerGender("Female"), "Female is displayed");
        UiAssertions.visible(room.playerGender("Male"), "Male is displayed");
        room.selectPlayerGender("Female");
        UiAssertions.visible(room.selectedPlayerGender("Female"), "Female is selected");
        room.selectPlayerGender("Male");
        UiAssertions.visible(room.selectedPlayerGender("Male"), "Male is selected");
        UiAssertions.hidden(room.selectedPlayerGender("Female"), "Female is no longer selected");
    }
    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 64: Проверка состояния режима обучения по умолчанию и его отключения")
    public void disableTrainingModeInSoloQuest(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        assertThat(room.trainingMode(Language.EN)).isChecked();
        room.disableTrainingMode(Language.EN);
        assertThat(room.trainingMode(Language.EN)).not().isChecked();
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 65: Проверка состояния флажка «Я новичок» по умолчанию и его включения")
    public void enableNewbieModeInSoloQuest(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        assertThat(room.newbieMode(Language.EN)).not().isChecked();
        room.enableNewbieMode(Language.EN);
        assertThat(room.newbieMode(Language.EN)).isChecked();
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 66: Проверка состояния флажка «Наставник» по умолчанию и его отключения")
    public void disableMentorModeInSoloQuest(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        assertThat(room.mentorMode(Language.EN)).isChecked();
        room.disableMentorMode(Language.EN);
        assertThat(room.mentorMode(Language.EN)).not().isChecked();
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 67: Отображение подсказки для выбора уровня сложности")
    public void showDifficultyLevelTooltip(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        room.hoverDifficultyInfo(Language.EN);
        UiAssertions.visible(room.difficultyTooltip(Language.EN), "the difficulty level tooltip is displayed");
        UiAssertions.text(room.difficultyTooltip(Language.EN),
                "You can start a new level or return to a completed one.",
                "the difficulty level tooltip explains the available levels");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 68: Обновление цели и описания цели при выборе игры «Антиоксиданты и молодость»")
    public void updateGoalForAntioxidantsAndYouth(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        room.ensureDifferentQuestSelected("Antioxidants and youth", "Stress and adaptation");
        String previousGoal = room.goal(Language.EN).innerText();
        String previousDescription = room.goalDescription(Language.EN).innerText();
        room.selectQuest("Antioxidants and youth");
        UiAssertions.visible(room.selectedQuest("Antioxidants and youth"), "Antioxidants and youth is selected");
        UiAssertions.text(room.goal(Language.EN), "Support long term cellular resilience and adaptability under daily stress.",
                "the goal matches Antioxidants and youth");
        UiAssertions.text(room.goalDescription(Language.EN),
                "You enhance cellular protection against daily damage so energy is preserved, skin appears healthier, and recovery from stress and fatigue becomes faster and more stable.",
                "the goal description matches Antioxidants and youth");
        assertNotEquals(room.goal(Language.EN).innerText(), previousGoal, "The goal changes after selecting the quest");
        assertNotEquals(room.goalDescription(Language.EN).innerText(), previousDescription,
                "The goal description changes after selecting the quest");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 69: Обновление цели и описания цели при выборе игры «Дефициты и насыщение»")
    public void updateGoalForDeficienciesAndRestoration(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        room.ensureDifferentQuestSelected("Deficiencies and restoration", "Stress and adaptation");
        String previousGoal = room.goal(Language.EN).innerText();
        String previousDescription = room.goalDescription(Language.EN).innerText();
        room.selectQuest("Deficiencies and restoration");
        UiAssertions.visible(room.selectedQuest("Deficiencies and restoration"), "Deficiencies and restoration is selected");
        UiAssertions.text(room.goal(Language.EN),
                "Restore nutrient balance so the body no longer operates in a constant state of shortage.",
                "the goal matches Deficiencies and restoration");
        UiAssertions.text(room.goalDescription(Language.EN),
                "You build a nutritional support system that ensures vitamins, minerals, and essential compounds are properly absorbed so energy, mood, and overall well being remain stable and consistent.",
                "the goal description matches Deficiencies and restoration");
        assertNotEquals(room.goal(Language.EN).innerText(), previousGoal, "The goal changes after selecting the quest");
        assertNotEquals(room.goalDescription(Language.EN).innerText(), previousDescription,
                "The goal description changes after selecting the quest");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 70: Обновление цели и описания цели при выборе игры «Сердце и сосуды»")
    public void updateGoalForHeartAndBloodVessels(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        room.ensureDifferentQuestSelected("Heart and blood vessels", "Stress and adaptation");
        String previousGoal = room.goal(Language.EN).innerText();
        String previousDescription = room.goalDescription(Language.EN).innerText();
        room.selectQuest("Heart and blood vessels");
        UiAssertions.visible(room.selectedQuest("Heart and blood vessels"), "Heart and blood vessels is selected");
        UiAssertions.text(room.goal(Language.EN),
                "Support the heart and blood vessels so that they function reliably and remain resilient under daily stress.",
                "the goal matches Heart and blood vessels");
        UiAssertions.text(room.goalDescription(Language.EN),
                "You strengthen the cardiovascular system as a foundation of resilience so it can return the body to balance more quickly after physical strain and daily stress fluctuations.",
                "the goal description matches Heart and blood vessels");
        assertNotEquals(room.goal(Language.EN).innerText(), previousGoal, "The goal changes after selecting the quest");
        assertNotEquals(room.goalDescription(Language.EN).innerText(), previousDescription,
                "The goal description changes after selecting the quest");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 71: Обновление цели и описания цели при выборе игры «Сексуальная энергия»")
    public void updateGoalForSexualVitality(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        room.ensureDifferentQuestSelected("Sexual vitality", "Stress and adaptation");
        String previousGoal = room.goal(Language.EN).innerText();
        String previousDescription = room.goalDescription(Language.EN).innerText();
        room.selectQuest("Sexual vitality");
        UiAssertions.visible(room.selectedQuest("Sexual vitality"), "Sexual vitality is selected");
        UiAssertions.text(room.goal(Language.EN),
                "Stabilize sexual vitality so it becomes a consistent and integrated part of life rather than a rare or unpredictable state.",
                "the goal matches Sexual vitality");
        UiAssertions.text(room.goalDescription(Language.EN),
                "You support the body so desire, arousal, and endurance arise naturally and remain stable even under stress, fatigue, and the fast pace of urban life.",
                "the goal description matches Sexual vitality");
        assertNotEquals(room.goal(Language.EN).innerText(), previousGoal, "The goal changes after selecting the quest");
        assertNotEquals(room.goalDescription(Language.EN).innerText(), previousDescription,
                "The goal description changes after selecting the quest");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 72: Обновление цели и описания цели при выборе игры «Вода и минералы»")
    public void updateGoalForWaterAndMinerals(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        room.ensureDifferentQuestSelected("Water and minerals", "Stress and adaptation");
        String previousGoal = room.goal(Language.EN).innerText();
        String previousDescription = room.goalDescription(Language.EN).innerText();
        room.selectQuest("Water and minerals");
        UiAssertions.visible(room.selectedQuest("Water and minerals"), "Water and minerals is selected");
        UiAssertions.text(room.goal(Language.EN),
                "Establish hydration and mineral balance as the foundation of steady energy and nervous system stability.",
                "the goal matches Water and minerals");
        UiAssertions.text(room.goalDescription(Language.EN),
                "You optimize hydration and mineral balance as a core regulatory system so water truly hydrates, minerals reach the cells, and metabolism, blood pressure, energy, and mood remain steady even in an urban environment.",
                "the goal description matches Water and minerals");
        assertNotEquals(room.goal(Language.EN).innerText(), previousGoal, "The goal changes after selecting the quest");
        assertNotEquals(room.goalDescription(Language.EN).innerText(), previousDescription,
                "The goal description changes after selecting the quest");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 73: Обновление цели и описания цели при выборе игры «Митохондрии и энергия»")
    public void updateGoalForMitochondriaAndEnergy(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        room.ensureDifferentQuestSelected("Mitochondria and energy", "Stress and adaptation");
        String previousGoal = room.goal(Language.EN).innerText();
        String previousDescription = room.goalDescription(Language.EN).innerText();
        room.selectQuest("Mitochondria and energy");
        UiAssertions.visible(room.selectedQuest("Mitochondria and energy"), "Mitochondria and energy is selected");
        UiAssertions.text(room.goal(Language.EN),
                "Build consistent cellular energy independent of stimulants or short term factors.",
                "the goal matches Mitochondria and energy");
        UiAssertions.text(room.goalDescription(Language.EN),
                "You optimize mitochondrial function so energy production remains steady throughout the day, stress is tolerated more effectively, and fatigue does not accumulate even in a fast paced urban rhythm.",
                "the goal description matches Mitochondria and energy");
        assertNotEquals(room.goal(Language.EN).innerText(), previousGoal, "The goal changes after selecting the quest");
        assertNotEquals(room.goalDescription(Language.EN).innerText(), previousDescription,
                "The goal description changes after selecting the quest");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 74: Обновление цели и описания цели при выборе игры «Сон и восстановление»")
    public void updateGoalForSleepAndRecovery(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        room.ensureDifferentQuestSelected("Sleep and recovery", "Stress and adaptation");
        String previousGoal = room.goal(Language.EN).innerText();
        String previousDescription = room.goalDescription(Language.EN).innerText();
        room.selectQuest("Sleep and recovery");
        UiAssertions.visible(room.selectedQuest("Sleep and recovery"), "Sleep and recovery is selected");
        UiAssertions.text(room.goal(Language.EN),
                "Establish sleep as a reliable source of restoration and energy renewal rather than simply time spent between one day and the next.",
                "the goal matches Sleep and recovery");
        UiAssertions.text(room.goalDescription(Language.EN),
                "You regulate sleep as a central recovery process so the brain clears waste overnight, cells reset, stress levels decrease, and mornings begin with clarity, stability, and sufficient internal resources.",
                "the goal description matches Sleep and recovery");
        assertNotEquals(room.goal(Language.EN).innerText(), previousGoal, "The goal changes after selecting the quest");
        assertNotEquals(room.goalDescription(Language.EN).innerText(), previousDescription,
                "The goal description changes after selecting the quest");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 75: Обновление цели и описания цели при выборе игры «Иммунитет и защита»")
    public void updateGoalForImmuneSystemAndDefense(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        room.ensureDifferentQuestSelected("Immune system and defense", "Stress and adaptation");
        String previousGoal = room.goal(Language.EN).innerText();
        String previousDescription = room.goalDescription(Language.EN).innerText();
        room.selectQuest("Immune system and defense");
        UiAssertions.visible(room.selectedQuest("Immune system and defense"), "Immune system and defense is selected");
        UiAssertions.text(room.goal(Language.EN),
                "Reinforce immune function so it serves as a reliable system of protection rather than a source of recurring fatigue and imbalance.",
                "the goal matches Immune system and defense");
        UiAssertions.text(room.goalDescription(Language.EN),
                "You learn to support immune function so it works calmly and consistently without extreme reactions, frequent breakdowns, or exhaustion. The system shifts the focus from temporary immune boosting to sustained internal protection, allowing the body to recover faster and handle stress more effectively.",
                "the goal description matches Immune system and defense");
        assertNotEquals(room.goal(Language.EN).innerText(), previousGoal, "The goal changes after selecting the quest");
        assertNotEquals(room.goalDescription(Language.EN).innerText(), previousDescription,
                "The goal description changes after selecting the quest");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 76: Обновление цели и описания цели при выборе игры «Память и внимание»")
    public void updateGoalForMemoryAndFocus(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        room.ensureDifferentQuestSelected("Memory and focus", "Stress and adaptation");
        String previousGoal = room.goal(Language.EN).innerText();
        String previousDescription = room.goalDescription(Language.EN).innerText();
        room.selectQuest("Memory and focus");
        UiAssertions.visible(room.selectedQuest("Memory and focus"), "Memory and focus is selected");
        UiAssertions.text(room.goal(Language.EN),
                "Strengthen memory and attention so they remain reliable even under high workload and intensive learning.",
                "the goal matches Memory and focus");
        UiAssertions.text(room.goalDescription(Language.EN),
                "You support balanced brain function so concentration, memory, and learning remain steady even during periods of intensive mental work.",
                "the goal description matches Memory and focus");
        assertNotEquals(room.goal(Language.EN).innerText(), previousGoal, "The goal changes after selecting the quest");
        assertNotEquals(room.goalDescription(Language.EN).innerText(), previousDescription,
                "The goal description changes after selecting the quest");
    }
}
