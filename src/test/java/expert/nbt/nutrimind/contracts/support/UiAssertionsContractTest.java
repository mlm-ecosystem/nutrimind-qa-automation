package expert.nbt.nutrimind.contracts.support;

import expert.nbt.nutrimind.support.UiAssertions;
import java.net.URI;
import java.util.regex.Pattern;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

/** Browser-free route-matching contracts for UI assertions. */
public final class UiAssertionsContractTest {
    @Test
    public void JavaUrlPatternsKeepJavaEscapingAndMatchWholeAddresses() {
        String exactBase = "https://play.example.test/path+with.dot/";
        Pattern expected = Pattern.compile("^" + Pattern.quote(exactBase) + "(?:\\?.*)?$");
        assertTrue(UiAssertions.matchesUrlPattern(exactBase, expected));
        assertTrue(UiAssertions.matchesUrlPattern(exactBase + "?refid=4564", expected));
        assertFalse(UiAssertions.matchesUrlPattern("https://other.example.test/path+with.dot/", expected));
        assertFalse(UiAssertions.matchesUrlPattern("https://play.example.test/pathZZwith.dot/", expected));
    }

    @Test
    public void optionalQueryRequiresExactOriginAndPathAndNeverAcceptsFragments() {
        URI expected = URI.create("https://play.example.test/login/");
        assertTrue(UiAssertions.matchesUrlAllowingQuery(expected, "https://play.example.test/login/"));
        assertTrue(UiAssertions.matchesUrlAllowingQuery(expected, "https://play.example.test/login/?refid=4564"));
        assertTrue(UiAssertions.matchesUrlAllowingQuery(expected, "https://play.example.test:443/login/"));
        assertFalse(UiAssertions.matchesUrlAllowingQuery(expected, "https://other.example.test/login/"));
        assertFalse(UiAssertions.matchesUrlAllowingQuery(expected, "https://play.example.test/other/"));
        assertFalse(UiAssertions.matchesUrlAllowingQuery(expected, "https://play.example.test/login/#fragment"));

        URI requiredQuery = URI.create("https://play.example.test/login/?refid=4564");
        assertTrue(UiAssertions.matchesUrlAllowingQuery(requiredQuery,
                "https://play.example.test/login/?refid=4564"));
        assertFalse(UiAssertions.matchesUrlAllowingQuery(requiredQuery,
                "https://play.example.test/login/?refid=old"));
    }

    @Test
    public void roomUrlRequiresAnIdentifierSegmentOnTheConfiguredOrigin() {
        URI origin = URI.create("https://play.example.test/");
        assertTrue(UiAssertions.matchesUrlWithRoomId(origin,
                "https://play.example.test/en/room/8dd81d41-ed0c-11f1-bd61-7cc2554f518a"));
        assertTrue(UiAssertions.matchesUrlWithRoomId(origin, "https://play.example.test/en/room/123"));
        assertFalse(UiAssertions.matchesUrlWithRoomId(origin,
                "https://other.example.test/en/room/8dd81d41-ed0c-11f1-bd61-7cc2554f518a"));
        assertFalse(UiAssertions.matchesUrlWithRoomId(origin, "https://play.example.test/en/room/not-an-id"));
        assertFalse(UiAssertions.matchesUrlWithRoomId(origin, "https://play.example.test/v1/123/room"));
    }

    @Test
    public void assertionMessagesIncludeSmokeIdAndExpectedBehavior() {
        assertEquals(UiAssertions.formatExpectedLabel("the button is disabled", "Smoke - 16: Player name validation"),
                "Expected [Smoke - 16]: the button is disabled");
        assertEquals(UiAssertions.formatExpectedLabel("the page opens", "utility check"),
                "Expected: the page opens");
    }
}
