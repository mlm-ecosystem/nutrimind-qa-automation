package expert.nbt.nutrimind.components;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import expert.nbt.nutrimind.i18n.Language;
import java.util.regex.Pattern;

/** Page-local language selector that waits for both its code and a translated marker. */
public final class LanguageSwitcher {
    private final Page page;

    public LanguageSwitcher(Page page) { this.page = page; }

    public Locator button() {
        return page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName(Pattern.compile("^(UK|RU|EN)$", Pattern.CASE_INSENSITIVE)));
    }

    public Language currentLanguage() { return Language.fromCode(button().innerText().trim()); }

    public void select(Language expected, Locator translatedMarker) {
        if (!currentLanguage().equals(expected)) {
            button().click();
            page.getByRole(AriaRole.MENUITEM, new Page.GetByRoleOptions()
                    .setName(Pattern.compile("^" + expected.code() + "$", Pattern.CASE_INSENSITIVE))).click();
        }
        page.waitForCondition(() -> currentLanguage().equals(expected));
        translatedMarker.waitFor();
    }
}
