package expert.nbt.nutrimind.components;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.BrowserContext;
import expert.nbt.nutrimind.config.TestConfig;
import java.net.URI;
import java.util.List;
import java.util.UUID;

/** Clipboard operations isolated to the current Playwright context and configured app origin. */
public final class ClipboardComponent {
    private final Page page;
    private final String origin;

    public ClipboardComponent(Page page, TestConfig config) {
        this.page = page;
        URI base = URI.create(config.game(""));
        this.origin = base.getScheme() + "://" + base.getRawAuthority();
    }

    public String copyFrom(Locator copyButton) {
        page.context().grantPermissions(List.of("clipboard-read", "clipboard-write"),
                new BrowserContext.GrantPermissionsOptions().setOrigin(origin));
        String sentinel = "nutrimind-clipboard-sentinel-" + UUID.randomUUID();
        page.evaluate("value => navigator.clipboard.writeText(value)", sentinel);
        copyButton.click();
        page.waitForCondition(() -> {
            String current = readText();
            return current != null && !current.isBlank() && !sentinel.equals(current);
        });
        String copied = readText();
        if (copied == null || copied.isBlank() || sentinel.equals(copied)) {
            throw new IllegalStateException("The copy action did not replace the isolated clipboard value");
        }
        return copied;
    }

    private String readText() {
        return (String) page.evaluate("() => navigator.clipboard.readText()");
    }
}
