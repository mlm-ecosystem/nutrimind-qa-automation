package expert.nbt.nutrimind.api;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import expert.nbt.nutrimind.config.Credentials;
import expert.nbt.nutrimind.config.TestConfig;
import expert.nbt.nutrimind.pages.game.GameBoardPage;
import expert.nbt.nutrimind.support.RoomCleanup;
import java.util.Map;

public final class SoloGameApiScenario {
    private final TestConfig config;
    private final AuthApiClient auth;

    public SoloGameApiScenario(TestConfig config) {
        this.config = config;
        this.auth = new AuthApiClient(config);
    }

    public GameBoardPage open(Page page, Credentials account, int questId, int cardKitId, Runnable protect) {
        protect.run();
        AuthApiClient.AuthenticatedSession session = auth.login(account);
        RoomApiClient rooms = new RoomApiClient(session.request());
        GameApiClient games = new GameApiClient(session.request());
        RoomApiClient.Room room = rooms.createSoloRoom();
        RoomCleanup.register(() -> rooms.delete(room));
        Map<String, Object> player = rooms.createStarter(room);
        games.configureStarter(room, player, questId, cardKitId);

        Map<String, Object> quest = games.questInfo(questId);

        page.navigate(config.game(""));
        page.evaluate("state => Object.entries(state).forEach(([k,v]) => sessionStorage.setItem(k, JSON.stringify(v)))",
                Map.of("user", session.user(), "player", player, "app_language", "en",
                        "typeGame", "quest", "gamePeople", "one", "QuestInfo", quest));
        page.navigate(config.game("lobby/" + room.uuid()));
        Locator lobby = page.locator("app-tmp-wt-finished");
        lobby.waitFor();
        page.waitForFunction("() => sessionStorage.getItem('Fields') && sessionStorage.getItem('questsAll')");
        publishStartedGame(lobby, games.startSoloGame(room));
        GameBoardPage board = new GameBoardPage(page, config, protect);
        board.waitUntilReady();
        return board;
    }

    private static void publishStartedGame(Locator lobby, String startResponse) {
        // The REST endpoint starts the room. The client builds the board and publishes it to Firebase.
        lobby.evaluate("""
                async (element, response) => {
                    const {room} = JSON.parse(response);
                    const lobby = window.ng?.getComponent(element);
                    if (!lobby) throw new Error("Board setup requires Angular debug APIs in the test environment");
                    if (room.uuid !== lobby.roomInfo().uuid) throw new Error("Started room does not match the lobby");
                    const player = room.players.find(p => p.player_id === lobby.player().player_id);
                    player.my_field = lobby.fieldBuilder.playerFields(room.players, player, room.type);
                    player.successesInGame = 0;
                    room.playersFields = lobby.fieldBuilder.playersFieldId;
                    await lobby.rdUse.updateStatusGameInprogress(player.player_id, room);
                }
                """, startResponse);
    }
}
