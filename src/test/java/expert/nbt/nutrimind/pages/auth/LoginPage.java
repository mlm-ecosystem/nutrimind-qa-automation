package expert.nbt.nutrimind.pages.auth;

import expert.nbt.nutrimind.pages.BasePage;
import expert.nbt.nutrimind.pages.game.ChooseGameTypePage;
import expert.nbt.nutrimind.components.LanguageSwitcher;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import expert.nbt.nutrimind.config.TestConfig;
import expert.nbt.nutrimind.config.Credentials;
import expert.nbt.nutrimind.i18n.Language;
import expert.nbt.nutrimind.i18n.UiText;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SuppressWarnings("resource")
public final class LoginPage extends BasePage {
    private static final Logger log = LoggerFactory.getLogger(LoginPage.class);
    private final Runnable privacy;
    private final Runnable onLogout;
    private Language language = Language.UK;
    private UiText uiText = new UiText(language);
    private final LanguageSwitcher languageSwitcher;

    public LoginPage(Page page, TestConfig routes, Runnable privacy) {
        this(page, routes, privacy, () -> { });
    }
    public LoginPage(Page page, TestConfig routes, Runnable privacy, Runnable onLogout) {
        super(page, routes);
        this.privacy = privacy;
        this.onLogout = onLogout;
        this.languageSwitcher = new LanguageSwitcher(page);
    }
    private Locator email() { return page().getByLabel(uiText.text("login.email"), new Page.GetByLabelOptions().setExact(true)); }
    public Locator password() {
        return page().getByLabel(uiText.text("login.password"), new Page.GetByLabelOptions().setExact(true));
    }
    public Locator passwordVisibilityButton() {
        return page().getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions()
                .setName(Pattern.compile("^(?:Show|Hide) password$", Pattern.CASE_INSENSITIVE)));
    }
    public Locator submitButton() { return button(uiText.text("login.submit")); }
    public Locator title() { return page().getByText(Pattern.compile("^Nutri\\s*Mind$")); }
    public Locator subtitle() {
        return page().getByText(uiText.text("login.subtitle"), new Page.GetByTextOptions().setExact(true));
    }
    private Locator recoveryLink() { return link(uiText.text("login.recovery")); }
    private Locator registrationLink() { return link(uiText.text("login.registration")); }
    public Locator languageSwitcher() { return languageSwitcher.button(); }
    public boolean isLoginFormVisible() { return email().isVisible(); }
    public Locator loginError() {
        return page().getByText(uiText.text("login.error"), new Page.GetByTextOptions().setExact(true))
                .filter(new Locator.FilterOptions().setVisible(true)).first();
    }
    public void open() {
        log.info("Opening login page");
        page().navigate(routes().game(""));
        waitUntilReady();
    }
    public void reload() {
        page().reload();
        waitUntilReady();
    }
    @Override protected void waitForPageContent() {
        email().waitFor(); password().waitFor(); submitButton().waitFor();
    }
    public void selectLanguage(String language) {
        selectLanguage(Language.fromCode(language));
    }
    public void selectLanguage(Language language) {
        UiText expectedTexts = new UiText(language);
        log.info("Selecting interface language: {}", language.code());
        languageSwitcher.select(language, page().getByText(expectedTexts.text("login.subtitle"),
                new Page.GetByTextOptions().setExact(true)));
        this.language = language;
        this.uiText = expectedTexts;
        waitUntilReady();
    }
    public void submitCredentials(Credentials credentials) {
        privacy.run();
        email().fill(credentials.username()); password().fill(credentials.password()); submitButton().click();
    }
    public void protectPrivateInput() { privacy.run(); }
    public void togglePasswordVisibility() {
        String typeBeforeClick = password().getAttribute("type");
        passwordVisibilityButton().click();
        page().waitForCondition(() -> !typeBeforeClick.equals(password().getAttribute("type")));
    }
    public ChooseGameTypePage login(Credentials credentials) {
        submitCredentials(credentials);
        return ready(new ChooseGameTypePage(page(), routes(), privacy, language, onLogout));
    }
    public RecoveryPage openRecovery() {
        log.info("Opening recovery entry page");
        return ready(new RecoveryPage(page().waitForPopup(() -> recoveryLink().click()), routes()));
    }
    public RegistrationPage openRegistration() {
        log.info("Opening registration page");
        return ready(new RegistrationPage(page().waitForPopup(() -> registrationLink().click()), routes()));
    }
    public ChooseGameTypePage openAuthenticatedGame() {
        privacy.run();
        page().navigate(routes().game("step-one"));
        return ready(new ChooseGameTypePage(page(), routes(), privacy, languageSwitcher.currentLanguage(), onLogout));
    }
    public void openProtectedRoute() {
        page().navigate(routes().game("step-one"));
        waitUntilReady();
    }
}
