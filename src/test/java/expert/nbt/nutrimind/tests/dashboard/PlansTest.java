package expert.nbt.nutrimind.tests.dashboard;

import expert.nbt.nutrimind.tests.BaseTest;

import expert.nbt.nutrimind.pages.game.ChooseGameTypePage;
import expert.nbt.nutrimind.pages.dashboard.PlansModal;

import expert.nbt.nutrimind.config.Credentials;
import expert.nbt.nutrimind.i18n.Language;
import expert.nbt.nutrimind.support.UiAssertions;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;

@Epic("NutriMind")
@Feature("Smoke")
@Severity(SeverityLevel.CRITICAL)
public final class PlansTest extends BaseTest {
    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 53: Прокрутка списка возможностей тарифа Free до пункта «Управление игроками»")
    public void scrollFreePlanToPlayerManagement(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        PlansModal plans = game.openPlans();
        UiAssertions.visible(plans.planTitle("Free"), "the Free plan is displayed");
        plans.scrollPlanToPlayerManagement("Free");
        UiAssertions.text(plans.playerManagementFeature("Free"), "Player management", "the Player management feature is fully visible after scrolling the Free plan");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 54: Прокрутка списка возможностей тарифа Starter до пункта «Управление игроками»")
    public void scrollStarterPlanToPlayerManagement(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        PlansModal plans = game.openPlans();
        UiAssertions.visible(plans.planTitle("Starter"), "the Starter plan is displayed");
        plans.scrollPlanToPlayerManagement("Starter");
        UiAssertions.text(plans.playerManagementFeature("Starter"), "Player management", "the Player management feature is fully visible after scrolling the Starter plan");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 55: Прокрутка списка возможностей тарифа Business до пункта «Управление игроками»")
    public void scrollBusinessPlanToPlayerManagement(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        PlansModal plans = game.openPlans();
        UiAssertions.visible(plans.planTitle("Business"), "the Business plan is displayed");
        plans.scrollPlanToPlayerManagement("Business");
        UiAssertions.text(plans.playerManagementFeature("Business"), "Player management", "the Player management feature is fully visible after scrolling the Business plan");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 56: Прокрутка списка возможностей тарифа Ultimate до пункта «Управление игроками»")
    public void scrollUltimatePlanToPlayerManagement(Credentials user) {
        ChooseGameTypePage game = openAuthenticatedGame(user, Language.EN);
        game.openNavigationMenu();
        PlansModal plans = game.openPlans();
        UiAssertions.visible(plans.planTitle("Ultimate"), "the Ultimate plan is displayed");
        plans.scrollPlanToPlayerManagement("Ultimate");
        UiAssertions.text(plans.playerManagementFeature("Ultimate"), "Player management", "the Player management feature is fully visible after scrolling the Ultimate plan");
    }
}
