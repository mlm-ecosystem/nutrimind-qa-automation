package expert.nbt.nutrimind.api;

import expert.nbt.nutrimind.config.Credentials;
import expert.nbt.nutrimind.pages.game.GameBoardPage;
import expert.nbt.nutrimind.support.UiAssertions;
import expert.nbt.nutrimind.tests.BaseTest;
import org.testng.annotations.Test;

public final class SoloQuestBoardTest extends BaseTest {
    @Test(dataProvider = "primaryUser", description = "API prepares a solo QUEST and UI opens the game board")
    public void openStartedSoloQuest(Credentials user) {
        GameBoardPage board = new SoloGameApiScenario(config)
                .open(login().page(), user, 117, 17, login()::protectPrivateInput);
        UiAssertions.enabled(board.makeAMoveButton(), "the solo player can make the first move");
    }
}
