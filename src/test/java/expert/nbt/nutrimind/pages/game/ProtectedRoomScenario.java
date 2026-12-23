package expert.nbt.nutrimind.pages.game;

import com.microsoft.playwright.BrowserContext;
import expert.nbt.nutrimind.config.Credentials;
import expert.nbt.nutrimind.config.TestConfig;
import expert.nbt.nutrimind.support.RoomCleanup;
import expert.nbt.nutrimind.support.LinkContract;
import com.microsoft.playwright.PlaywrightException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;

/** Coordinates the two-account UI flow for a room created by the test itself. */
@SuppressWarnings("resource") // BrowserSession owns and closes these Playwright pages after each test.
public final class ProtectedRoomScenario {
    private final TestConfig config;
    private final Runnable privacy;
    private final Function<Credentials, ChooseGameTypePage> ownerAuthenticator;
    private final Function<Credentials, ChooseGameTypePage> guestAuthenticator;
    private String roomName;
    private String roomCode;
    private WaitingForPlayersPage ownerWaiting;
    private BrowserContext guestContext;
    private String invitationLink;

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

    public void createUnprotectedRoomAndCopyInvitation(Credentials owner) {
        roomName = "Проверка 98 " + LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMdd HHmmssSSS"));
        CreateNewGamePlayInTeamPage teamGame = ownerAuthenticator.apply(owner).chooseTeamGame().selectOrganizer();
        teamGame.enterGameName(roomName);
        if (!teamGame.securityCode().inputValue().isEmpty()) {
            throw new AssertionError("Security code must be empty for an invitation-only room");
        }
        teamGame.selectNumberOfPlayers(2);
        EditingRoomPage editingRoom = teamGame.createGame();
        editingRoom.enterPlayerName("Player One");
        ownerWaiting = editingRoom.saveEdits();
        RoomCleanup.register(this::closeCreatedRoom);
        invitationLink = ownerWaiting.openShareTheGame().copyInvitationLink();
        LinkContract.requireHttpUrl(invitationLink);
    }

    public EditingRoomPage openInvitationAsAuthenticatedPlayer(Credentials player) {
        if (invitationLink == null) throw new IllegalStateException("Invitation link has not been copied");
        ChooseGameTypePage playerGame = guestAuthenticator.apply(player);
        guestContext = playerGame.page().context();
        try {
            playerGame.page().navigate(invitationLink);
        } catch (PlaywrightException failure) {
            throw new IllegalStateException("The invitation link could not be opened", failure);
        }
        EditingRoomPage playerRoom = new EditingRoomPage(playerGame.page(), config, privacy);
        playerRoom.heading().waitFor();
        return playerRoom;
    }

    public String roomName() { return roomName; }
    public String roomCode() { return roomCode; }
    public String incorrectCode() { return roomCode.equals("0000") ? "0001" : "0000"; }

    public boolean authenticatedPlayerOpenedCreatedRoom(EditingRoomPage playerRoom) {
        return RoomCleanup.roomKey(ownerWaiting.page().url())
                .equals(RoomCleanup.roomKey(playerRoom.page().url()));
    }

    private void closeCreatedRoom() {
        if (guestContext != null) guestContext.close();
        guestContext = null;
        if (ownerWaiting != null && !ownerWaiting.page().isClosed()) {
            EditingRoomPage ownerRoom = new EditingRoomPage(ownerWaiting.page(), config, privacy);
            ownerRoom.cancelIfStillEditing();
        }
    }
}
