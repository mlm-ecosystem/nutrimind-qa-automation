package expert.nbt.nutrimind.pages.game;

import com.microsoft.playwright.BrowserContext;
import expert.nbt.nutrimind.config.Credentials;
import expert.nbt.nutrimind.config.TestConfig;
import expert.nbt.nutrimind.support.RoomCleanup;
import java.util.function.Function;

/** Coordinates the two-account UI flow for a room created by the test itself. */
public final class ProtectedRoomScenario {
    private final TestConfig config;
    private final Runnable privacy;
    private final Function<Credentials, ChooseGameTypePage> ownerAuthenticator;
    private final Function<Credentials, ChooseGameTypePage> guestAuthenticator;
    private String roomName;
    private String roomCode;
    private WaitingForPlayersPage ownerWaiting;
    private BrowserContext guestContext;

    public ProtectedRoomScenario(TestConfig config, Runnable privacy,
                                 Function<Credentials, ChooseGameTypePage> ownerAuthenticator,
                                 Function<Credentials, ChooseGameTypePage> guestAuthenticator) {
        this.config = config;
        this.privacy = privacy;
        this.ownerAuthenticator = ownerAuthenticator;
        this.guestAuthenticator = guestAuthenticator;
    }

    public void createRoomAs(Credentials owner, String name, String code) {
        this.roomName = name;
        this.roomCode = code;

        CreateNewGamePlayInTeamPage teamGame = ownerAuthenticator.apply(owner).chooseTeamGame().selectOrganizer();
        teamGame.enterGameName(name);
        teamGame.enterSecurityCode(code);
        teamGame.selectNumberOfPlayers(2);
        EditingRoomPage editingRoom = teamGame.createGame();
        editingRoom.enterPlayerName("Player One");
        ownerWaiting = editingRoom.saveEdits();

        // The room is owned by the primary account; cleanup takes ownership back
        // from whichever account is active when the test finishes.
        RoomCleanup.register(this::closeCreatedRoom);
    }

    public JoinTheGamePage openAsGuest(Credentials guest) {
        ChooseGameTypePage guestGame = guestAuthenticator.apply(guest);
        guestContext = guestGame.page().context();
        return guestGame.chooseTeamGame().selectGuest();
    }

    public String roomName() { return roomName; }
    public String roomCode() { return roomCode; }
    public String incorrectCode() { return roomCode.equals("0000") ? "0001" : "0000"; }

    private void closeCreatedRoom() {
        try {
            if (guestContext != null) guestContext.close();
            guestContext = null;
            if (ownerWaiting != null && !ownerWaiting.page().isClosed()) {
                EditingRoomPage ownerRoom = new EditingRoomPage(ownerWaiting.page(), config, privacy);
                ownerRoom.cancelIfStillEditing();
            }
        } catch (RuntimeException cleanupFailure) {
            throw cleanupFailure;
        }
    }
}
