package expert.nbt.nutrimind.contracts.i18n;

import expert.nbt.nutrimind.i18n.Language;
import expert.nbt.nutrimind.i18n.UiText;
import java.util.Set;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

/** Browser-free checks for explicitly maintained UI expectation resources. */
public final class LocalizationContractTest {
    @Test
    public void supportedLanguageResourcesHaveTheSameNonEmptyKeys() {
        Set<String> expectedKeys = null;
        for (Language language : Language.supported()) {
            UiText text = new UiText(language);
            if (expectedKeys == null) expectedKeys = text.keys();
            assertEquals(text.keys(), expectedKeys, "Resource keys must match for " + language.code());
            for (String key : text.keys()) {
                assertFalse(text.text(key).isBlank(), language.code() + " has a blank value for " + key);
            }
        }
    }

    @Test
    public void unknownLanguagesAndMissingTextNeverFallBackSilently() {
        assertThrows(IllegalArgumentException.class, () -> Language.fromCode("FR"));
        assertThrows(IllegalArgumentException.class, () -> Language.fromCode(null));
        assertThrows(IllegalArgumentException.class, () -> new UiText(Language.EN).text("unknown.key"));
    }
}
