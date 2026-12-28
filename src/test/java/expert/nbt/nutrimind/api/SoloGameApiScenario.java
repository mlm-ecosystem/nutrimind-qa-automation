package expert.nbt.nutrimind.api;

import com.microsoft.playwright.Page;
import expert.nbt.nutrimind.config.Credentials;
import expert.nbt.nutrimind.config.TestConfig;
import expert.nbt.nutrimind.pages.game.GameBoardPage;
import expert.nbt.nutrimind.pages.game.EditingRoomPage;
import expert.nbt.nutrimind.pages.game.WaitingForPlayersPage;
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

        page.navigate(config.game(""));
        page.evaluate("state => Object.entries(state).forEach(([k,v]) => sessionStorage.setItem(k, JSON.stringify(v)))",
                Map.of("user", session.user(), "player", player, "app_language", "en",
                        "typeGame", "quest", "gamePeople", "one"));
        // The API prepares the room/player payload only. Keep the remaining transition
        // in the UI so Angular initializes the room state exactly as a real user flow.
        page.navigate(config.game("waiting/" + room.uuid()));
        EditingRoomPage editing = new EditingRoomPage(page, config, protect);
        WaitingForPlayersPage waiting = editing.saveEdits();
        return waiting.startTheGame();
    }
}
