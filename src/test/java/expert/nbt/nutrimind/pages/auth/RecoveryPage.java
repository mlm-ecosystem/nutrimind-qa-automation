package expert.nbt.nutrimind.pages.auth;

import expert.nbt.nutrimind.pages.BasePage;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.*;
import expert.nbt.nutrimind.config.TestConfig;

// Pages are borrowed from BrowserSession; closing the context releases all tabs.
@SuppressWarnings("resource")
public final class RecoveryPage extends BasePage {
    public RecoveryPage(Page page, TestConfig routes) { super(page, routes); }
    private Locator resetLink() { return link("reset it."); }
    private Locator email() { return page().getByPlaceholder("Email", new Page.GetByPlaceholderOptions().setExact(true)); }
    public Locator heading() {
        return page().getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Request password reset").setExact(true));
    }
    public Locator formControls() {
        return email().or(button("Send")).filter(new Locator.FilterOptions().setVisible(true));
    }
    @Override protected void waitForPageContent() {
        Locator selectedLanguage = page().getByText("UK", new Page.GetByTextOptions().setExact(true))
                .or(page().getByText("RU", new Page.GetByTextOptions().setExact(true)))
                .or(page().getByText("EN", new Page.GetByTextOptions().setExact(true)))
                .filter(new Locator.FilterOptions().setVisible(true)).first();
        selectedLanguage.waitFor();
        if (!selectedLanguage.innerText().trim().equalsIgnoreCase("EN")) {
            selectedLanguage.hover();
            page().getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("English").setExact(true))
                    .filter(new Locator.FilterOptions().setVisible(true)).click();
            waitForPageLoad();
        }
        resetLink().waitFor();
    }
    public void openPasswordReset() {
        resetLink().click();
        waitForPageLoad();
        email().waitFor();
    }
}
