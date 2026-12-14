package expert.nbt.nutrimind.support;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PageAssertions;
import java.net.URI;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.testng.ITestResult;
import org.testng.Reporter;
import static org.testng.Assert.fail;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** Retrying UI assertions with fixed timeouts and safe observed values in failure messages. */
public final class UiAssertions {
    public static final double ASSERTION_TIMEOUT_MS = 30_000;

    private UiAssertions() { }

    public static void visible(Locator locator, String expected) {
        visible(locator, expected, ASSERTION_TIMEOUT_MS);
    }

    public static void visible(Locator locator, String expected, Double timeout) {
        double timeoutMs = timeout == null ? ASSERTION_TIMEOUT_MS : timeout;
        try {
            assertThat(locator).hasCount(1, new LocatorAssertions.HasCountOptions().setTimeout(timeoutMs));
            assertThat(locator).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(timeoutMs));
        } catch (AssertionError | PlaywrightException failure) {
            fail(expectedLabel(expected) + ". Actual: " + actualVisibility(locator));
        }
    }

    public static void hidden(Locator locator, String expected) {
        try {
            assertThat(locator).isHidden(new LocatorAssertions.IsHiddenOptions().setTimeout(ASSERTION_TIMEOUT_MS));
        } catch (AssertionError | PlaywrightException failure) {
            fail(expectedLabel(expected) + ". Actual: " + actualVisibility(locator));
        }
    }

    public static void text(Locator locator, String expectedText, String expected) {
        try {
            assertThat(locator).hasCount(1, new LocatorAssertions.HasCountOptions().setTimeout(ASSERTION_TIMEOUT_MS));
            assertThat(locator).hasText(expectedText, textOptions());
        } catch (AssertionError | PlaywrightException failure) {
            fail(expectedLabel(expected) + ". Actual text: " + actualText(locator));
        }
    }

    public static void texts(Locator locator, String[] expectedTexts, String expected) {
        try {
            assertThat(locator).hasText(expectedTexts, textOptions());
        } catch (AssertionError | PlaywrightException failure) {
            fail(expectedLabel(expected) + ". Actual texts: " + actualTexts(locator));
        }
    }

    public static void containsText(Locator locator, String expectedText, String expected) {
        try {
            assertThat(locator).hasCount(1, new LocatorAssertions.HasCountOptions().setTimeout(ASSERTION_TIMEOUT_MS));
            assertThat(locator).containsText(expectedText,
                    new LocatorAssertions.ContainsTextOptions().setIgnoreCase(true).setUseInnerText(true)
                            .setTimeout(ASSERTION_TIMEOUT_MS));
        } catch (AssertionError | PlaywrightException failure) {
            fail(expectedLabel(expected) + ". Actual text: " + actualText(locator));
        }
    }

    public static void url(Page page, Pattern expectedUrl, String expected) {
        try {
            page.waitForCondition(() -> matchesUrlPattern(page.url(), expectedUrl),
                    new Page.WaitForConditionOptions().setTimeout(ASSERTION_TIMEOUT_MS));
        } catch (PlaywrightException failure) {
            fail(expectedLabel(expected) + ". Actual URL: " + actualUrl(page));
        }
    }

    public static void url(Page page, String expectedUrl, String expected) {
        try {
            assertThat(page).hasURL(expectedUrl,
                    new PageAssertions.HasURLOptions().setTimeout(ASSERTION_TIMEOUT_MS));
        } catch (AssertionError | PlaywrightException failure) {
            fail(expectedLabel(expected) + ". Actual URL: " + actualUrl(page));
        }
    }

    public static void urlAllowingQuery(Page page, String expectedUrl, String expected) {
        URI expectedUri = URI.create(expectedUrl);
        try {
            page.waitForCondition(() -> matchesUrlAllowingQuery(expectedUri, page.url()),
                    new Page.WaitForConditionOptions().setTimeout(ASSERTION_TIMEOUT_MS));
        } catch (PlaywrightException | IllegalArgumentException failure) {
            fail(expectedLabel(expected) + ". Actual URL: " + actualUrl(page));
        }
    }

    public static void urlWithRoomId(Page page, String baseUrl, String expected) {
        URI expectedOrigin = URI.create(baseUrl);
        try {
            page.waitForCondition(() -> matchesUrlWithRoomId(expectedOrigin, page.url()),
                    new Page.WaitForConditionOptions().setTimeout(ASSERTION_TIMEOUT_MS));
        } catch (PlaywrightException | IllegalArgumentException failure) {
            fail(expectedLabel(expected) + ". Actual URL: " + actualUrl(page));
        }
    }

    private static boolean sameOriginAndPath(URI expected, URI actual) {
        return sameOrigin(expected, actual)
                && expected.getPath().equals(actual.getPath());
    }

    private static boolean sameOrigin(URI expected, URI actual) {
        return expected.getScheme() != null && actual.getScheme() != null
                && expected.getHost() != null && actual.getHost() != null
                && expected.getScheme().equalsIgnoreCase(actual.getScheme())
                && expected.getHost().equalsIgnoreCase(actual.getHost())
                && effectivePort(expected) == effectivePort(actual);
    }

    private static int effectivePort(URI uri) {
        if (uri.getPort() >= 0) return uri.getPort();
        return "https".equalsIgnoreCase(uri.getScheme()) ? 443
                : "http".equalsIgnoreCase(uri.getScheme()) ? 80 : -1;
    }

    private static boolean isUuid(String segment) {
        try { return UUID.fromString(segment).toString().equalsIgnoreCase(segment); }
        catch (IllegalArgumentException invalidUuid) { return false; }
    }

    public static boolean matchesUrlPattern(String actualUrl, Pattern expectedUrl) {
        return expectedUrl.matcher(actualUrl).matches();
    }

    public static boolean matchesUrlAllowingQuery(URI expected, String actualUrl) {
        try {
            URI actual = URI.create(actualUrl);
            return expected.getScheme() != null && expected.getHost() != null
                    && actual.getScheme() != null && actual.getHost() != null
                    && sameOriginAndPath(expected, actual)
                    && (expected.getQuery() == null || expected.getQuery().equals(actual.getQuery()))
                    && actual.getFragment() == null;
        } catch (IllegalArgumentException invalidUrl) {
            return false;
        }
    }

    public static boolean matchesUrlWithRoomId(URI expectedOrigin, String actualUrl) {
        try {
            URI actual = URI.create(actualUrl);
            if (actual.getFragment() != null || !sameOrigin(expectedOrigin, actual)) return false;
            String[] segments = actual.getPath().split("/");
            for (String segment : segments) {
                if (isUuid(segment)) return true;
            }
            String finalSegment = segments.length == 0 ? "" : segments[segments.length - 1];
            return finalSegment.matches("\\d+");
        } catch (IllegalArgumentException invalidUrl) {
            return false;
        }
    }

    public static void count(Locator locator, int expectedCount, String expected) {
        try {
            assertThat(locator).hasCount(expectedCount,
                    new LocatorAssertions.HasCountOptions().setTimeout(ASSERTION_TIMEOUT_MS));
        } catch (AssertionError | PlaywrightException failure) {
            fail(expectedLabel(expected) + ". Actual count: " + count(locator));
        }
    }

    public static void attribute(Locator locator, String name, String expectedValue, String expected) {
        requireOne(locator, expected);
        if (expectedValue == null) {
            waitFor(locator.page(), () -> Boolean.FALSE.equals(locator.evaluate(
                    "(element, attributeName) => element.hasAttribute(attributeName)", name)), expected,
                    "the attribute was still present");
            return;
        }
        try {
            assertThat(locator).hasAttribute(name, expectedValue,
                    new LocatorAssertions.HasAttributeOptions().setTimeout(ASSERTION_TIMEOUT_MS));
        } catch (AssertionError | PlaywrightException failure) {
            fail(expectedLabel(expected) + ". Actual attribute " + name + ": " + actualAttribute(locator, name));
        }
    }

    public static void attributeContains(Locator locator, String name, String expectedValue, String expected) {
        requireOne(locator, expected);
        Map<String, String> arguments = Map.of("name", name, "expected", expectedValue);
        waitFor(locator.page(), () -> Boolean.TRUE.equals(locator.evaluate("""
                (element, argument) => {
                  const value = element.getAttribute(argument.name);
                  return value !== null && value.includes(argument.expected);
                }
                """, arguments)), expected, "the attribute did not contain the expected value");
    }

    public static void value(Locator locator, String expectedValue, String expected) {
        try {
            assertThat(locator).hasCount(1, new LocatorAssertions.HasCountOptions().setTimeout(ASSERTION_TIMEOUT_MS));
            assertThat(locator).hasValue(expectedValue,
                    new LocatorAssertions.HasValueOptions().setTimeout(ASSERTION_TIMEOUT_MS));
        } catch (AssertionError | PlaywrightException failure) {
            fail(expectedLabel(expected) + ". Actual value: " + actualValue(locator));
        }
    }

    public static void notBlank(Locator locator, String expected) {
        try {
            assertThat(locator).hasCount(1, new LocatorAssertions.HasCountOptions().setTimeout(ASSERTION_TIMEOUT_MS));
        } catch (AssertionError | PlaywrightException failure) {
            fail(expectedLabel(expected) + ". Actual value: " + actualValue(locator));
        }
        waitFor(locator.page(), () -> !locator.inputValue().isBlank(), expected,
                "the field remained empty or contained only whitespace");
    }

    public static void enabled(Locator locator, String expected) {
        requireOne(locator, expected);
        try {
            assertThat(locator).isEnabled(new LocatorAssertions.IsEnabledOptions().setTimeout(ASSERTION_TIMEOUT_MS));
        } catch (AssertionError | PlaywrightException failure) {
            fail(expectedLabel(expected) + ". Actual enabled: " + actualEnabled(locator));
        }
    }

    public static void disabled(Locator locator, String expected) {
        requireOne(locator, expected);
        try {
            assertThat(locator).isDisabled(new LocatorAssertions.IsDisabledOptions().setTimeout(ASSERTION_TIMEOUT_MS));
        } catch (AssertionError | PlaywrightException failure) {
            fail(expectedLabel(expected) + ". Actual enabled: " + actualEnabled(locator));
        }
    }

    private static LocatorAssertions.HasTextOptions textOptions() {
        return new LocatorAssertions.HasTextOptions().setIgnoreCase(true).setUseInnerText(true)
                .setTimeout(ASSERTION_TIMEOUT_MS);
    }

    private static void requireOne(Locator locator, String expected) {
        try {
            assertThat(locator).hasCount(1, new LocatorAssertions.HasCountOptions().setTimeout(ASSERTION_TIMEOUT_MS));
        } catch (AssertionError | PlaywrightException failure) {
            fail(expectedLabel(expected) + ". Actual count: " + count(locator));
        }
    }

    private static void waitFor(Page page, java.util.function.BooleanSupplier condition,
                                String expected, String actual) {
        try {
            page.waitForCondition(condition, new Page.WaitForConditionOptions().setTimeout(ASSERTION_TIMEOUT_MS));
        } catch (PlaywrightException failure) {
            fail(expectedLabel(expected) + ". Actual: " + actual + ".");
        }
    }

    private static String actualVisibility(Locator locator) {
        int count = count(locator);
        if (count != 1) return "count=" + count + "; visibility=unavailable";
        try { return "count=1; visible=" + locator.isVisible(); }
        catch (RuntimeException unavailable) { return "count=1; visibility=unavailable"; }
    }

    private static String actualText(Locator locator) {
        int count = count(locator);
        if (count != 1) return "<unavailable; count=" + count + ">";
        try { return quote(locator.innerText(new Locator.InnerTextOptions().setTimeout(1_000))); }
        catch (RuntimeException unavailable) { return "<unavailable>"; }
    }

    private static String actualTexts(Locator locator) {
        try { return locator.allInnerTexts().stream().map(UiAssertions::quote).toList().toString(); }
        catch (RuntimeException unavailable) { return "<unavailable>"; }
    }

    private static String actualAttribute(Locator locator, String name) {
        try { return quote(locator.getAttribute(name)); }
        catch (RuntimeException unavailable) { return "<unavailable>"; }
    }

    private static String actualValue(Locator locator) {
        if (isSensitiveInput(locator)) return "[REDACTED]";
        try { return quote(locator.inputValue(new Locator.InputValueOptions().setTimeout(1_000))); }
        catch (RuntimeException unavailable) { return "<unavailable>"; }
    }

    private static boolean isSensitiveInput(Locator locator) {
        try {
            String type = String.valueOf(locator.getAttribute("type"));
            String label = (String.valueOf(locator.getAttribute("aria-label")) + " "
                    + String.valueOf(locator.getAttribute("placeholder"))).toLowerCase();
            return "password".equalsIgnoreCase(type) || "email".equalsIgnoreCase(type)
                    || label.contains("password") || label.contains("e-mail") || label.contains("email");
        } catch (RuntimeException unavailable) { return true; }
    }

    private static String actualEnabled(Locator locator) {
        try { return String.valueOf(locator.isEnabled()); }
        catch (RuntimeException unavailable) { return "unavailable"; }
    }

    private static String actualUrl(Page page) {
        try {
            URI uri = URI.create(page.url());
            String route = uri.getScheme() + "://" + uri.getRawAuthority() + uri.getRawPath();
            return quote(route + (uri.getQuery() == null ? "" : "?[query redacted]")
                    + (uri.getFragment() == null ? "" : "#[fragment redacted]"));
        } catch (RuntimeException unavailable) { return "<unavailable>"; }
    }

    private static int count(Locator locator) {
        try { return locator.count(); }
        catch (RuntimeException unavailable) { return -1; }
    }

    private static String quote(String value) {
        if (value == null) return "<null>";
        String compact = value.replaceAll("\\s+", " ").trim();
        if (compact.length() > 500) compact = compact.substring(0, 500) + "…";
        return "\"" + compact.replace("\"", "\\\"") + "\"";
    }

    private static String expectedLabel(String expected) {
        ITestResult result = Reporter.getCurrentTestResult();
        String description = result == null || result.getMethod() == null ? null : result.getMethod().getDescription();
        return formatExpectedLabel(expected, description);
    }

    public static String formatExpectedLabel(String expected, String description) {
        if (description != null) {
            Matcher smokeId = Pattern.compile("Smoke\\s*-\\s*\\d+").matcher(description);
            if (smokeId.find()) return "Expected [" + smokeId.group() + "]: " + expected;
        }
        return "Expected: " + expected;
    }
}
