package expert.nbt.nutrimind.contracts.support;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import expert.nbt.nutrimind.config.TestConfig;
import expert.nbt.nutrimind.pages.game.EditingRoomPage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import org.testng.annotations.Test;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.testng.Assert.assertEquals;

public final class EditingRoomRolesContractTest {
    @Test
    public void checksOnlyTheSingleVisibleRoleWithoutClickingItAgain() {
        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions().setHeadless(true);
        String channel = System.getenv("DOM_TEST_CHROMIUM_CHANNEL");
        if (channel != null && !channel.isBlank()) options.setChannel(channel);
        Playwright.CreateOptions runtime = new Playwright.CreateOptions()
                .setEnv(Map.of("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1"));
        try (Playwright playwright = Playwright.create(runtime);
             Browser browser = playwright.chromium().launch(options);
             Page page = browser.newPage()) {
            page.setContent("""
                    <div class="item-rq selected" style="pointer-events:none">
                      <span class="title-rq">Only role</span>
                      <span class="description-rq">Only goal</span>
                    </div>
                    <div class="item-rq" hidden><span class="title-rq">Unavailable role</span></div>
                    """);
            page.setDefaultTimeout(2000);
            EditingRoomPage room = new EditingRoomPage(page, TestConfig.from(new Properties()), () -> {});
            List<String> selected = new ArrayList<>();
            room.selectEachAvailableRole(selected::add);
            assertEquals(selected, List.of("Only role"));
            assertThat(room.selectedRole("Only role")).isVisible();
            assertEquals(room.roleGoal("Only role"), "Only goal");
        }
    }
}
