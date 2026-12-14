package expert.nbt.nutrimind.contracts.support;

import expert.nbt.nutrimind.support.LinkContract;
import java.net.URI;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

/** Pure URL and refid examples; does not navigate to external pages. */
public final class LinkContractTest {
    @Test
    public void acceptsHttpLinksAndComparesOriginAndPathWithoutQueryNoise() {
        URI copied = LinkContract.requireHttpUrl("https://forms.example.test/questionnaire/why-energy?refid=qa%2B123");
        URI opened = LinkContract.requireHttpUrl("https://forms.example.test/questionnaire/why-energy?refid=qa%2B123&source=smoke");

        LinkContract.requireSameOriginAndPath(copied, opened);
        assertEquals(LinkContract.requireReferralId(copied), "qa+123");
        assertTrue(LinkContract.hasReferralId(opened, "qa+123"));
    }

    @Test
    public void acceptsDefaultDocumentRedirect() {
        URI root = LinkContract.requireHttpUrl("https://nutrimind.game.nbt.expert/en/?refid=current");
        URI document = LinkContract.requireHttpUrl("https://nutrimind.game.nbt.expert/en/main.html?refid=current");
        LinkContract.requireSameOriginAndPath(root, document);
    }

    @Test
    public void rejectsMissingOrStaleReferralIdAndForeignOriginOrPath() {
        URI expected = LinkContract.requireHttpUrl("https://forms.example.test/questionnaire/one?refid=current");
        URI missing = LinkContract.requireHttpUrl("https://forms.example.test/questionnaire/one");
        URI stale = LinkContract.requireHttpUrl("https://forms.example.test/questionnaire/one?refid=old");
        URI foreign = LinkContract.requireHttpUrl("https://other.example.test/questionnaire/one?refid=current");
        URI wrongPath = LinkContract.requireHttpUrl("https://forms.example.test/questionnaire/two?refid=current");

        assertThrows(IllegalArgumentException.class, () -> LinkContract.requireReferralId(missing));
        assertFalse(LinkContract.hasReferralId(stale, "current"));
        assertThrows(AssertionError.class, () -> LinkContract.requireSameOriginAndPath(expected, foreign));
        assertThrows(AssertionError.class, () -> LinkContract.requireSameOriginAndPath(expected, wrongPath));
        assertThrows(IllegalArgumentException.class, () -> LinkContract.requireHttpUrl("javascript:alert(1)"));
        assertThrows(IllegalArgumentException.class,
                () -> LinkContract.requireHttpUrl("https://user:password@forms.example.test/private"));
        assertThrows(IllegalArgumentException.class, () -> LinkContract.requireReferralId(
                LinkContract.requireHttpUrl("https://forms.example.test/questionnaire/one?refid=one&refid=two")));
    }
}
