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
public final class SoloGameTest extends BaseTest {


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

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 77: Обновление цели и описания цели при выборе игры «Лимфа и очищение»")
    public void updateGoalForLymphaticSystemAndDetoxification(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        room.ensureDifferentQuestSelected("Lymphatic system and detoxification", "Stress and adaptation");
        String previousGoal = room.goal(Language.EN).innerText();
        String previousDescription = room.goalDescription(Language.EN).innerText();
        room.selectQuest("Lymphatic system and detoxification");
        UiAssertions.visible(room.selectedQuest("Lymphatic system and detoxification"), "Lymphatic system and detoxification is selected");
        UiAssertions.text(room.goal(Language.EN),
                "Support efficient elimination processes to reduce heaviness and fluid retention.",
                "the goal matches Lymphatic system and detoxification");
        UiAssertions.text(room.goalDescription(Language.EN),
                "You regulate the lymphatic system so excess fluid and metabolic waste do not stagnate but are eliminated through movement, breathing, bowel function, and restorative sleep.",
                "the goal description matches Lymphatic system and detoxification");
        assertNotEquals(room.goal(Language.EN).innerText(), previousGoal, "The goal changes after selecting the quest");
        assertNotEquals(room.goalDescription(Language.EN).innerText(), previousDescription,
                "The goal description changes after selecting the quest");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 78: Обновление цели и описания цели при выборе игры «Зрение и глаза»")
    public void updateGoalForVisionAndEyeHealth(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        room.ensureDifferentQuestSelected("Vision and eye health", "Stress and adaptation");
        String previousGoal = room.goal(Language.EN).innerText();
        String previousDescription = room.goalDescription(Language.EN).innerText();
        room.selectQuest("Vision and eye health");
        UiAssertions.visible(room.selectedQuest("Vision and eye health"), "Vision and eye health is selected");
        UiAssertions.text(room.goal(Language.EN),
                "Promote visual stability and comfort despite fatigue, screen exposure, and chronic overload.",
                "the goal matches Vision and eye health");
        UiAssertions.text(room.goalDescription(Language.EN),
                "You help your eyes tolerate screen exposure, blue light, and stress more comfortably so they recover faster, tire less easily, and maintain focus without tension, dryness, or discomfort.",
                "the goal description matches Vision and eye health");
        assertNotEquals(room.goal(Language.EN).innerText(), previousGoal, "The goal changes after selecting the quest");
        assertNotEquals(room.goalDescription(Language.EN).innerText(), previousDescription,
                "The goal description changes after selecting the quest");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 79: Обновление цели и описания цели при выборе игры «Стресс и адаптация»")
    public void updateGoalForStressAndAdaptation(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        room.ensureDifferentQuestSelected("Stress and adaptation", "Vision and eye health");
        String previousGoal = room.goal(Language.EN).innerText();
        String previousDescription = room.goalDescription(Language.EN).innerText();
        room.selectQuest("Stress and adaptation");
        UiAssertions.visible(room.selectedQuest("Stress and adaptation"), "Stress and adaptation is selected");
        UiAssertions.text(room.goal(Language.EN),
                "Train the body to respond to stress calmly and recover effectively.",
                "the goal matches Stress and adaptation");
        UiAssertions.text(room.goalDescription(Language.EN),
                "You retrain the nervous system to move out of constant tension so it can activate when needed and relax after demand. Stress no longer accumulates daily or drain energy reserves.",
                "the goal description matches Stress and adaptation");
        assertNotEquals(room.goal(Language.EN).innerText(), previousGoal, "The goal changes after selecting the quest");
        assertNotEquals(room.goalDescription(Language.EN).innerText(), previousDescription,
                "The goal description changes after selecting the quest");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 80: Обновление цели и описания цели при выборе игры «Энергия и ресурс»")
    public void updateGoalForEnergyAndResilience(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        room.ensureDifferentQuestSelected("Energy and resilience", "Stress and adaptation");
        String previousGoal = room.goal(Language.EN).innerText();
        String previousDescription = room.goalDescription(Language.EN).innerText();
        room.selectQuest("Energy and resilience");
        UiAssertions.visible(room.selectedQuest("Energy and resilience"), "Energy and resilience is selected");
        UiAssertions.text(room.goal(Language.EN),
                "Build energy that remains steady and manageable rather than dependent on unpredictable external factors.",
                "the goal matches Energy and resilience");
        UiAssertions.text(room.goalDescription(Language.EN),
                "You learn to restore energy during the day and preserve it without sharp crashes so mental clarity remains, physical exhaustion decreases, and recovery happens naturally rather than through constant fatigue.",
                "the goal description matches Energy and resilience");
        assertNotEquals(room.goal(Language.EN).innerText(), previousGoal, "The goal changes after selecting the quest");
        assertNotEquals(room.goalDescription(Language.EN).innerText(), previousDescription,
                "The goal description changes after selecting the quest");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 81: Обновление цели и описания цели при выборе игры «Лёгкие и кислород»")
    public void updateGoalForLungsAndOxygen(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        room.ensureDifferentQuestSelected("Lungs and oxygen", "Stress and adaptation");
        String previousGoal = room.goal(Language.EN).innerText();
        String previousDescription = room.goalDescription(Language.EN).innerText();
        room.selectQuest("Lungs and oxygen");
        UiAssertions.visible(room.selectedQuest("Lungs and oxygen"), "Lungs and oxygen is selected");
        UiAssertions.text(room.goal(Language.EN),
                "Make breathing a steady source of energy instead of a hidden cause of fatigue.",
                "the goal matches Lungs and oxygen");
        UiAssertions.text(room.goalDescription(Language.EN),
                "You help the body use oxygen more efficiently from inhalation to the tissue level so energy increases, stress becomes easier to tolerate, and recovery accelerates.",
                "the goal description matches Lungs and oxygen");
        assertNotEquals(room.goal(Language.EN).innerText(), previousGoal, "The goal changes after selecting the quest");
        assertNotEquals(room.goalDescription(Language.EN).innerText(), previousDescription,
                "The goal description changes after selecting the quest");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 82: Обновление цели и описания цели при выборе игры «Нервы и эмоции»")
    public void updateGoalForNervousSystemAndEmotions(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        room.ensureDifferentQuestSelected("Nervous system and emotions", "Stress and adaptation");
        String previousGoal = room.goal(Language.EN).innerText();
        String previousDescription = room.goalDescription(Language.EN).innerText();
        room.selectQuest("Nervous system and emotions");
        UiAssertions.visible(room.selectedQuest("Nervous system and emotions"), "Nervous system and emotions is selected");
        UiAssertions.text(room.goal(Language.EN),
                "Stabilize the nervous system so that emotions don't disrupt overall balance.",
                "the goal matches Nervous system and emotions");
        UiAssertions.text(room.goalDescription(Language.EN),
                "You regulate the nervous system so mood and general state are less influenced by stress, noise, and fatigue, allowing greater calm, clarity, and stability throughout the day.",
                "the goal description matches Nervous system and emotions");
        assertNotEquals(room.goal(Language.EN).innerText(), previousGoal, "The goal changes after selecting the quest");
        assertNotEquals(room.goalDescription(Language.EN).innerText(), previousDescription,
                "The goal description changes after selecting the quest");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 83: Обновление цели и описания цели при выборе игры «Почки и водный баланс»")
    public void updateGoalForKidneysAndFluidBalance(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        room.ensureDifferentQuestSelected("Kidneys and fluid balance", "Stress and adaptation");
        String previousGoal = room.goal(Language.EN).innerText();
        String previousDescription = room.goalDescription(Language.EN).innerText();
        room.selectQuest("Kidneys and fluid balance");
        UiAssertions.visible(room.selectedQuest("Kidneys and fluid balance"), "Kidneys and fluid balance is selected");
        UiAssertions.text(room.goal(Language.EN),
                "Promote stable kidney function to maintain effective filtration and fluid regulation.",
                "the goal matches Kidneys and fluid balance");
        UiAssertions.text(room.goalDescription(Language.EN),
                "You regulate kidney function and fluid balance so filtration, detoxification, and fluid distribution occur smoothly and consistently without overload, even under stress, dehydration risk, and environmental burden.",
                "the goal description matches Kidneys and fluid balance");
        assertNotEquals(room.goal(Language.EN).innerText(), previousGoal, "The goal changes after selecting the quest");
        assertNotEquals(room.goalDescription(Language.EN).innerText(), previousDescription,
                "The goal description changes after selecting the quest");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 84: Обновление цели и описания цели при выборе игры «Суставы и движение»")
    public void updateGoalForJointsAndMobility(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        room.ensureDifferentQuestSelected("Joints and mobility", "Stress and adaptation");
        String previousGoal = room.goal(Language.EN).innerText();
        String previousDescription = room.goalDescription(Language.EN).innerText();
        room.selectQuest("Joints and mobility");
        UiAssertions.visible(room.selectedQuest("Joints and mobility"), "Joints and mobility is selected");
        UiAssertions.text(room.goal(Language.EN),
                "Promote smooth movement and recovery to maintain joint comfort and flexibility.",
                "the goal matches Joints and mobility");
        UiAssertions.text(room.goalDescription(Language.EN),
                "You support joint tissue as a living, renewing structure by reducing low grade inflammation and oxidative stress, providing building blocks for cartilage and ligaments, and creating conditions where movement feels easier and recovery more consistent.",
                "the goal description matches Joints and mobility");
        assertNotEquals(room.goal(Language.EN).innerText(), previousGoal, "The goal changes after selecting the quest");
        assertNotEquals(room.goalDescription(Language.EN).innerText(), previousDescription,
                "The goal description changes after selecting the quest");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 85: Обновление цели и описания цели при выборе игры «ЖКТ и микробиом»")
    public void updateGoalForGastrointestinalTractAndMicrobiome(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        room.ensureDifferentQuestSelected("Gastrointestinal tract and microbiome", "Stress and adaptation");
        String previousGoal = room.goal(Language.EN).innerText();
        String previousDescription = room.goalDescription(Language.EN).innerText();
        room.selectQuest("Gastrointestinal tract and microbiome");
        UiAssertions.visible(room.selectedQuest("Gastrointestinal tract and microbiome"), "Gastrointestinal tract and microbiome is selected");
        UiAssertions.text(room.goal(Language.EN),
                "Strengthen gastrointestinal and microbiome function so they become a dependable foundation for well being and sustainable energy.",
                "the goal matches Gastrointestinal tract and microbiome");
        UiAssertions.text(room.goalDescription(Language.EN),
                "You restore balance in the gut and microbiome function so food is properly absorbed, the stomach remains comfortable, and energy, mood, and appetite stay steady and predictable.",
                "the goal description matches Gastrointestinal tract and microbiome");
        assertNotEquals(room.goal(Language.EN).innerText(), previousGoal, "The goal changes after selecting the quest");
        assertNotEquals(room.goalDescription(Language.EN).innerText(), previousDescription,
                "The goal description changes after selecting the quest");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 86: Обновление цели и описания цели при выборе игры «Печень и детокс»")
    public void updateGoalForLiverAndDetoxification(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        room.ensureDifferentQuestSelected("Liver and detoxification", "Stress and adaptation");
        String previousGoal = room.goal(Language.EN).innerText();
        String previousDescription = room.goalDescription(Language.EN).innerText();
        room.selectQuest("Liver and detoxification");
        UiAssertions.visible(room.selectedQuest("Liver and detoxification"), "Liver and detoxification is selected");
        UiAssertions.text(room.goal(Language.EN),
                "Support the liver in managing daily demands efficiently and without systemic strain.",
                "the goal matches Liver and detoxification");
        UiAssertions.text(room.goalDescription(Language.EN),
                "You support the liver in processing and eliminating excess substances so toxins, stress byproducts, and metabolic waste do not accumulate. As a result, heaviness decreases, energy stabilizes, and recovery after meals, stress, and daily urban load becomes easier.",
                "the goal description matches Liver and detoxification");
        assertNotEquals(room.goal(Language.EN).innerText(), previousGoal, "The goal changes after selecting the quest");
        assertNotEquals(room.goalDescription(Language.EN).innerText(), previousDescription,
                "The goal description changes after selecting the quest");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 87: Обновление цели и описания цели при выборе игры «Кожа, волосы, ногти»")
    public void updateGoalForSkinHairAndNails(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        room.ensureDifferentQuestSelected("Skin, hair, and nails", "Stress and adaptation");
        String previousGoal = room.goal(Language.EN).innerText();
        String previousDescription = room.goalDescription(Language.EN).innerText();
        room.selectQuest("Skin, hair, and nails");
        UiAssertions.visible(room.selectedQuest("Skin, hair, and nails"), "Skin, hair, and nails is selected");
        UiAssertions.text(room.goal(Language.EN),
                "Make the skin, hair, and nails strong and resilient so their condition and appearance don't depend on stress or nutrient deficiencies.",
                "the goal matches Skin, hair, and nails");
        UiAssertions.text(room.goalDescription(Language.EN),
                "You improve internal nourishment and protection of skin, hair, and nails so they receive sufficient resources for growth and renewal. As a result, their appearance is less affected by pollution, fatigue, and overload, and tissues become stronger and more resilient.",
                "the goal description matches Skin, hair, and nails");
        assertNotEquals(room.goal(Language.EN).innerText(), previousGoal, "The goal changes after selecting the quest");
        assertNotEquals(room.goalDescription(Language.EN).innerText(), previousDescription,
                "The goal description changes after selecting the quest");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 88: Обновление цели и описания цели при выборе игры «Город и питание»")
    public void updateGoalForUrbanLivingAndNutrition(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        room.ensureDifferentQuestSelected("Urban living and nutrition", "Stress and adaptation");
        String previousGoal = room.goal(Language.EN).innerText();
        String previousDescription = room.goalDescription(Language.EN).innerText();
        room.selectQuest("Urban living and nutrition");
        UiAssertions.visible(room.selectedQuest("Urban living and nutrition"), "Urban living and nutrition is selected");
        UiAssertions.text(room.goal(Language.EN),
                "Reduce the burden of modern urban environment and diet and restore the body’s capacity for recovery.",
                "the goal matches Urban living and nutrition");
        UiAssertions.text(room.goalDescription(Language.EN),
                "You adjust nutrition and nutrient support so the body can better handle excess sugar, processed foods, and environmental toxins, while the liver, skin, gut, and immune system operate in protection and renewal mode rather than chronic overload.",
                "the goal description matches Urban living and nutrition");
        assertNotEquals(room.goal(Language.EN).innerText(), previousGoal, "The goal changes after selecting the quest");
        assertNotEquals(room.goalDescription(Language.EN).innerText(), previousDescription,
                "The goal description changes after selecting the quest");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 89: Обновление цели и описания цели при выборе игры «Репродукция и гормоны»")
    public void updateGoalForReproductiveHealthAndHormones(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        room.ensureDifferentQuestSelected("Reproductive health and hormones", "Stress and adaptation");
        String previousGoal = room.goal(Language.EN).innerText();
        String previousDescription = room.goalDescription(Language.EN).innerText();
        room.selectQuest("Reproductive health and hormones");
        UiAssertions.visible(room.selectedQuest("Reproductive health and hormones"), "Reproductive health and hormones is selected");
        UiAssertions.text(room.goal(Language.EN),
                "Balance the hormonal system so it remains stable rather than becoming a source of repeated disruption.",
                "the goal matches Reproductive health and hormones");
        UiAssertions.text(room.goalDescription(Language.EN),
                "You regulate hormonal function so hormones work in coordination, support reproductive health, stabilize mood and energy levels, and help the body recover smoothly without sharp fluctuations.",
                "the goal description matches Reproductive health and hormones");
        assertNotEquals(room.goal(Language.EN).innerText(), previousGoal, "The goal changes after selecting the quest");
        assertNotEquals(room.goalDescription(Language.EN).innerText(), previousDescription,
                "The goal description changes after selecting the quest");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 90: Обновление цели и описания цели при выборе игры «Гормоны и обмен»")
    public void updateGoalForHormonesAndMetabolism(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        room.ensureDifferentQuestSelected("Hormones and metabolism", "Stress and adaptation");
        String previousGoal = room.goal(Language.EN).innerText();
        String previousDescription = room.goalDescription(Language.EN).innerText();
        room.selectQuest("Hormones and metabolism");
        UiAssertions.visible(room.selectedQuest("Hormones and metabolism"), "Hormones and metabolism is selected");
        UiAssertions.text(room.goal(Language.EN),
                "Regulate hormones and metabolism so the body functions steadily instead of breaking down under strain.",
                "the goal matches Hormones and metabolism");
        UiAssertions.text(room.goalDescription(Language.EN),
                "You restore balance in hormonal and metabolic systems so energy remains stable, appetite and weight do not fluctuate unpredictably, and stress does not trigger overeating, excess weight gain, or chronic fatigue.",
                "the goal description matches Hormones and metabolism");
        assertNotEquals(room.goal(Language.EN).innerText(), previousGoal, "The goal changes after selecting the quest");
        assertNotEquals(room.goalDescription(Language.EN).innerText(), previousDescription,
                "The goal description changes after selecting the quest");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 91: Обновление цели и описания цели при выборе игры «Защита от экоугроз»")
    public void updateGoalForProtectionFromEnvironmentalStressors(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("QUEST");
        EditingRoomPage room = soloGame.createGame();
        room.ensureDifferentQuestSelected("Protection from environmental stressors", "Stress and adaptation");
        String previousGoal = room.goal(Language.EN).innerText();
        String previousDescription = room.goalDescription(Language.EN).innerText();
        room.selectQuest("Protection from environmental stressors");
        UiAssertions.visible(room.selectedQuest("Protection from environmental stressors"), "Protection from environmental stressors is selected");
        UiAssertions.text(room.goal(Language.EN),
                "Strengthen the body’s ability to manage environmental stress while preserving clarity and energy.",
                "the goal matches Protection from environmental stressors");
        UiAssertions.text(room.goalDescription(Language.EN),
                "You strengthen protective systems so toxins, polluted air, and urban stress have less impact on well being, mood, and energy, allowing recovery to happen more efficiently in daily life.",
                "the goal description matches Protection from environmental stressors");
        assertNotEquals(room.goal(Language.EN).innerText(), previousGoal, "The goal changes after selecting the quest");
        assertNotEquals(room.goalDescription(Language.EN).innerText(), previousDescription,
                "The goal description changes after selecting the quest");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 112: Переход к настройке одиночной игры с типом «Роль»")
    public void openSoloRoleGameSettings(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("ROLE");
        UiAssertions.text(soloGame.selectedButton("ROLE"), "Selected", "ROLE is selected");
        UiAssertions.enabled(soloGame.createButton(), "Create is enabled after selecting ROLE");
        EditingRoomPage room = soloGame.createGame();
        UiAssertions.text(room.heading(), "Editing a room", "Create opens the room settings for the solo ROLE game");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 113: Выбор ролей на странице редактирования комнаты")
    public void selectRolesInSoloRoom(Credentials user) {
        CreateNewGameSoloPage soloGame = openAuthenticatedGame(user, Language.EN).chooseSoloGame();
        soloGame.selectGameType("ROLE");
        EditingRoomPage room = soloGame.createGame();
        UiAssertions.text(room.heading(), "Editing a room", "the solo ROLE room opens");

        String nightShiftWorker = "Рабочий на ночных дежурствах";
        room.selectRole(nightShiftWorker);
        UiAssertions.visible(room.selectedRole(nightShiftWorker), "the selected role is highlighted: " + nightShiftWorker);
        UiAssertions.text(room.goal(Language.EN), room.roleGoal(nightShiftWorker), "Goal matches the role card: " + nightShiftWorker);
        UiAssertions.containsText(room.goalDescription(Language.EN), "Мужчина или женщина на ночных дежурствах",
                "Goal description matches the role: " + nightShiftWorker);

        String childlessCityResident = "Бездетный в мегаполисе";
        room.selectRole(childlessCityResident);
        UiAssertions.visible(room.selectedRole(childlessCityResident), "the selected role is highlighted: " + childlessCityResident);
        UiAssertions.text(room.goal(Language.EN), room.roleGoal(childlessCityResident), "Goal matches the role card: " + childlessCityResident);
        UiAssertions.containsText(room.goalDescription(Language.EN), "Бездетный мужчина, работает в дневное время",
                "Goal description matches the role: " + childlessCityResident);

        String personWithObesity = "Человек с ожирением";
        room.selectRole(personWithObesity);
        UiAssertions.visible(room.selectedRole(personWithObesity), "the selected role is highlighted: " + personWithObesity);
        UiAssertions.text(room.goal(Language.EN), room.roleGoal(personWithObesity), "Goal matches the role card: " + personWithObesity);
        UiAssertions.containsText(room.goalDescription(Language.EN), "человек с избыточной массой тела или ожирением",
                "Goal description matches the role: " + personWithObesity);

        String tiredMother = "Уставшая мама";
        room.selectRole(tiredMother);
        UiAssertions.visible(room.selectedRole(tiredMother), "the selected role is highlighted: " + tiredMother);
        UiAssertions.text(room.goal(Language.EN), room.roleGoal(tiredMother), "Goal matches the role card: " + tiredMother);
        UiAssertions.containsText(room.goalDescription(Language.EN), "Уставшая мать маленьких детей",
                "Goal description matches the role: " + tiredMother);
    }
}
