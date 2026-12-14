package expert.nbt.nutrimind.components;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;

/** Shared dialog root, heading, and visibility lifecycle; dialog actions stay in their page objects. */
public final class DialogComponent {
    private final Page page;
    private final String headingText;

    public DialogComponent(Page page, String headingText) {
        this.page = page;
        this.headingText = headingText;
    }

    public Locator root() {
        return page.getByRole(AriaRole.DIALOG)
                .filter(new Locator.FilterOptions().setHasText(headingText));
    }

    public Locator heading() {
        return root().getByText(headingText, new Locator.GetByTextOptions().setExact(true));
    }

    public void waitUntilOpen() { heading().waitFor(); }

    public void waitUntilClosed() {
        root().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
    }
}
