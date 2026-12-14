package expert.nbt.nutrimind.contracts.support;

import expert.nbt.nutrimind.support.RoomCleanup;
import java.util.ArrayList;
import java.util.List;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

/** Browser-free checks for room ownership and invocation cleanup contracts. */
public final class RoomCleanupContractTest {
    @Test
    public void cleanupIsRestrictedToAnExactRoomPathSegment() {
        String roomId = "8dd81d41-ed0c-11f1-bd61-7cc2554f518a";
        assertEquals(RoomCleanup.roomKey("https://play.example.test/en/room/" + roomId), roomId);
        assertTrue(RoomCleanup.containsRoomKey("https://play.example.test/en/room/" + roomId, roomId));
        assertFalse(RoomCleanup.containsRoomKey("https://play.example.test/en/room/" + roomId + "-other", roomId));
        assertFalse(RoomCleanup.containsRoomKey("https://play.example.test/en/room/another", roomId));
    }

    @Test
    public void cleanupRunsOnlyActionsRegisteredForCurrentInvocationInReverseOrder() {
        List<Integer> order = new ArrayList<>();
        RoomCleanup.beginInvocation();
        RoomCleanup.register(() -> order.add(1));
        RoomCleanup.register(() -> order.add(2));
        try {
            RoomCleanup.cleanup();
            assertEquals(order, List.of(2, 1));
            RoomCleanup.cleanup();
            assertEquals(order, List.of(2, 1));
        } finally {
            RoomCleanup.endInvocation();
        }
    }

    @Test
    public void cleanupRunsRemainingActionsAndPreservesFailureDetails() {
        List<Integer> order = new ArrayList<>();
        RoomCleanup.beginInvocation();
        RoomCleanup.register(() -> order.add(1));
        RoomCleanup.register(() -> { throw new IllegalArgumentException("cleanup marker"); });
        try {
            IllegalStateException failure = expectThrows(IllegalStateException.class, RoomCleanup::cleanup);
            assertEquals(order, List.of(1));
            assertEquals(failure.getSuppressed().length, 1);
            assertEquals(failure.getSuppressed()[0].getMessage(), "cleanup marker");
        } finally {
            RoomCleanup.endInvocation();
        }
    }
}
