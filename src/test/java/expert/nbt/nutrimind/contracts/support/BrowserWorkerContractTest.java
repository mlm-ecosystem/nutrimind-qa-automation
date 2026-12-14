package expert.nbt.nutrimind.contracts.support;

import com.microsoft.playwright.*;
import expert.nbt.nutrimind.config.TestConfig;
import expert.nbt.nutrimind.pages.game.WaitingForPlayersPage;
import expert.nbt.nutrimind.support.BrowserSession;
import expert.nbt.nutrimind.support.SecretRedactor;
import java.util.List;
import java.util.Properties;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public final class BrowserWorkerContractTest {
    @Test
    public void rejectedStartFailsBeforeBoardWaitAndNextContextIsIsolated() {
        Properties properties = new Properties();
        properties.setProperty("headless", "true");
        TestConfig config = TestConfig.from(properties);
        SecretRedactor redactor = new SecretRedactor(List.of());
        Browser first;
        try {
            try (BrowserSession session = new BrowserSession(config, false, redactor)) {
                session.start();
                Page page = session.newPage();
                first = page.context().browser();
                page.route("https://room.test/**", route -> {
                    if (route.request().url().endsWith("/game-start")) {
                        route.fulfill(new Route.FulfillOptions().setStatus(400));
                    } else {
                        route.fulfill(new Route.FulfillOptions().setContentType("text/html").setBody("""
                                <button>Edit data</button><p>Preparing for the game</p>
                                <button onclick="fetch('/game-start', {method:'POST'})">Start the game</button>
                                """));
                    }
                });
                page.navigate("https://room.test/");
                page.evaluate("localStorage.setItem('room','previous')");
                WaitingForPlayersPage waiting = new WaitingForPlayersPage(page, config, session::protect);
                AssertionError failure = expectThrows(AssertionError.class, waiting::startTheGame);
                assertTrue(failure.getMessage().contains("HTTP 400 /game-start"));
            }
            try (BrowserSession session = new BrowserSession(config, false, redactor)) {
                session.start();
                Page next = session.newPage();
                assertSame(next.context().browser(), first);
                next.route("https://room.test/**", route -> route.fulfill(new Route.FulfillOptions().setBody("ok")));
                next.navigate("https://room.test/");
                assertNull(next.evaluate("localStorage.getItem('room')"));
            }
        } finally {
            BrowserSession.closeWorkers();
        }
    }
}
