package expert.nbt.nutrimind.contracts.support;

import expert.nbt.nutrimind.components.DialogComponent;
import expert.nbt.nutrimind.support.UiAssertions;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.Playwright;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

/** Exercises assertion semantics against a local synthetic DOM; it never opens NutriMind. */
@SuppressWarnings("resource")
public final class UiAssertionsDomContractTest {
    @Test
    public void textAssertionsPreserveVisibleTextWhitespaceCaseOrderAndCount() {
        try (Playwright playwright = Playwright.create()) {
            BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions().setHeadless(true);
            String channel = System.getenv("DOM_TEST_CHROMIUM_CHANNEL");
            if (channel != null && !channel.isBlank()) launchOptions.setChannel(channel);
            try (Browser browser = playwright.chromium().launch(launchOptions);
                 Page page = browser.newPage()) {
                page.setContent("""
                        <main>
                          <div id="headline">Hello   <span style="display:none">hidden fragment</span><b>WORLD</b></div>
                          <ul><li class="item"> First </li><li class="item">SECOND</li></ul>
                          <div id="copy">Several<br>lines of text</div>
                        </main>
                        """);
                UiAssertions.text(page.locator("#headline"), "hello world", "visible text is normalized, exact, and case-insensitive");
                UiAssertions.texts(page.locator(".item"), new String[]{"first", "second"}, "list text preserves order and count");
                UiAssertions.containsText(page.locator("#copy"), "several lines", "substring matching collapses line breaks");
            }
        }
    }

    @Test
    public void failureMessagesIncludeObservedTextButMaskCredentialValues() {
        try (Playwright playwright = Playwright.create()) {
            BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions().setHeadless(true);
            String channel = System.getenv("DOM_TEST_CHROMIUM_CHANNEL");
            if (channel != null && !channel.isBlank()) launchOptions.setChannel(channel);
            try (Browser browser = playwright.chromium().launch(launchOptions);
                 Page page = browser.newPage()) {
                page.setContent("<div id='actual'>Observed value</div><input id='password' type='password' value='secret-value'>");
                AssertionError textFailure = captureAssertion(
                        () -> UiAssertions.text(page.locator("#actual"), "Expected value", "text diagnostic"));
                assertTrue(textFailure.getMessage().contains("Actual text: \"Observed value\""));

                AssertionError valueFailure = captureAssertion(
                        () -> UiAssertions.value(page.locator("#password"), "expected", "password diagnostic"));
                assertTrue(valueFailure.getMessage().contains("[REDACTED]"));
                assertFalse(valueFailure.getMessage().contains("secret-value"));
            }
        }
    }

    private static AssertionError captureAssertion(Runnable assertion) {
        try {
            assertion.run();
            fail("Expected assertion to fail");
            return null;
        } catch (AssertionError failure) {
            return failure;
        }
    }

    @Test
    public void attributeAndVisibilityAssertionsDistinguishEmptyFromMissing() {
        try (Playwright playwright = Playwright.create()) {
            BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions().setHeadless(true);
            String channel = System.getenv("DOM_TEST_CHROMIUM_CHANNEL");
            if (channel != null && !channel.isBlank()) launchOptions.setChannel(channel);
            try (Browser browser = playwright.chromium().launch(launchOptions);
                 Page page = browser.newPage()) {
                page.setContent("""
                        <button id="empty" aria-label="" class="field invalid">Save</button>
                        <button id="missing" class="field" disabled>Save</button>
                        <div id="hidden" style="display:none">Hidden</div>
                        """);
                UiAssertions.attribute(page.locator("#empty"), "aria-label", "", "an empty attribute is present");
                UiAssertions.attribute(page.locator("#missing"), "aria-label", null, "the attribute is absent");
                UiAssertions.attributeContains(page.locator("#empty"), "class", "invalid", "class contains invalid");
                UiAssertions.visible(page.locator("#empty"), "the button is visible");
                UiAssertions.enabled(page.locator("#empty"), "the button is enabled");
                UiAssertions.hidden(page.locator("#hidden"), "the hidden element stays hidden");
                UiAssertions.disabled(page.locator("#missing"), "the button is disabled");
                assertThrows("a direct element read rejects a locator that matches multiple elements",
                        PlaywrightException.class, () -> page.locator(".field").getAttribute("aria-label"));
            }
        }
    }

    @Test
    public void dialogComponentScopesItsHeadingAndWaitsForDismissal() {
        try (Playwright playwright = Playwright.create()) {
            BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions().setHeadless(true);
            String channel = System.getenv("DOM_TEST_CHROMIUM_CHANNEL");
            if (channel != null && !channel.isBlank()) launchOptions.setChannel(channel);
            try (Browser browser = playwright.chromium().launch(launchOptions);
                 Page page = browser.newPage()) {
                page.setContent("<div role='dialog'><h2>Plans</h2><button>Close</button></div>");
                DialogComponent dialog = new DialogComponent(page, "Plans");
                dialog.waitUntilOpen();
                assertEquals(dialog.root().count(), 1);
                assertEquals(dialog.heading().innerText(), "Plans");
                page.locator("[role='dialog']").evaluate("element => element.remove()");
                dialog.waitUntilClosed();
            }
        }
    }
}
