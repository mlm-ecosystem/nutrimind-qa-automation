package expert.nbt.nutrimind.support;

import java.util.ArrayDeque;
import java.util.Deque;
import java.net.URI;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.concurrent.atomic.AtomicReference;
import com.microsoft.playwright.Page;

/** Tracks UI cleanup actions for resources created by the current TestNG invocation. */
public final class RoomCleanup {
    private static final ThreadLocal<Deque<Runnable>> ACTIONS = ThreadLocal.withInitial(ArrayDeque::new);

    private RoomCleanup() { }

    public static void beginInvocation() {
        ACTIONS.get().clear();
    }

    public static void register(Runnable cleanup) {
        ACTIONS.get().push(cleanup);
    }

    public static RoomRegistration prepareRoomCreation(Page page, Runnable cleanup) {
        String sourcePath = URI.create(page.url()).getPath();
        AtomicReference<String> roomKey = new AtomicReference<>();
        register(() -> {
            if (page.isClosed()) return;
            String currentUrl = page.url();
            String key = roomKey.get();
            if (key == null && !URI.create(currentUrl).getPath().equals(sourcePath)) {
                key = roomKeyIfAvailable(currentUrl);
            }
            if (key != null && containsRoomKey(currentUrl, key)) {
                cleanup.run();
                if (!page.isClosed() && containsRoomKey(page.url(), key)) {
                    throw new IllegalStateException("Room cleanup did not leave the created room");
                }
            }
        });
        return new RoomRegistration(page, sourcePath, roomKey);
    }

    public static final class RoomRegistration {
        private final Page page;
        private final String sourcePath;
        private final AtomicReference<String> roomKey;

        private RoomRegistration(Page page, String sourcePath, AtomicReference<String> roomKey) {
            this.page = page;
            this.sourcePath = sourcePath;
            this.roomKey = roomKey;
        }

        public void created() {
            String createdPath = URI.create(page.url()).getPath();
            if (createdPath.equals(sourcePath)) {
                throw new IllegalStateException("Room creation completed without leaving its creation page");
            }
            roomKey.set(RoomCleanup.roomKey(page.url()));
        }
    }

    public static boolean containsRoomKey(String url, String roomKey) {
        String path = URI.create(url).getPath();
        for (String segment : path.split("/")) if (segment.equals(roomKey)) return true;
        return false;
    }

    public static String roomKey(String url) {
        String key = roomKeyIfAvailable(url);
        if (key == null) throw new IllegalStateException("Created room URL does not contain a room identifier");
        return key;
    }

    private static String roomKeyIfAvailable(String url) {
        String path = URI.create(url).getPath();
        Matcher uuid = Pattern.compile("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}").matcher(path);
        if (uuid.find()) return uuid.group();
        String[] segments = path.split("/");
        String lastSegment = segments.length == 0 ? "" : segments[segments.length - 1];
        return lastSegment.matches("\\d+") ? lastSegment : null;
    }

    public static void cleanup() {
        Deque<Runnable> actions = ACTIONS.get();
        RuntimeException failure = null;
        while (!actions.isEmpty()) {
            try {
                actions.pop().run();
            } catch (RuntimeException cleanupFailure) {
                if (failure == null) failure = new IllegalStateException("Unable to clean up a room created by this test");
                failure.addSuppressed(cleanupFailure);
            }
        }
        if (failure != null) throw failure;
    }

    public static void endInvocation() {
        ACTIONS.remove();
    }
}
