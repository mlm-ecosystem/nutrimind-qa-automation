package expert.nbt.nutrimind.tests;

import expert.nbt.nutrimind.api.SoloGameApiScenario;
import expert.nbt.nutrimind.pages.game.GameBoardPage;
import expert.nbt.nutrimind.pages.auth.LoginPage;

import expert.nbt.nutrimind.config.*;
import expert.nbt.nutrimind.reporting.*;
import expert.nbt.nutrimind.support.*;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;
import org.testng.IHookable;
import org.testng.IHookCallBack;
import org.testng.SkipException;
import org.testng.annotations.*;
import expert.nbt.nutrimind.i18n.Language;
import expert.nbt.nutrimind.pages.game.ChooseGameTypePage;
import expert.nbt.nutrimind.pages.game.ProtectedRoomScenario;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Locator;

@Listeners(SecretSanitizingListener.class)
public abstract class BaseTest implements IHookable {
    private static final Logger log = LoggerFactory.getLogger(BaseTest.class);
    protected final TestConfig config = TestConfig.load();
    private final ThreadLocal<TestSession> current = new ThreadLocal<>();
    private static final AccountPool accounts = new AccountPool(TestConfig.load().users());
    private final ArtifactCollector artifacts = new ArtifactCollector(new AllureArtifactSink());

    private static final class TestSession {
        BrowserSession browser;
        LoginPage login;
        SecretRedactor redactor;
        RuntimeException setupFailure;
        boolean artifactsCollected;
        String artifactId = java.util.UUID.randomUUID().toString();
        List<Credentials> lease = List.of();
        boolean restoreGoogleAuthentication;
    }
    @Override
    public void run(IHookCallBack callback, ITestResult result) {
        TestSession session = current.get();
        CleanupResult.run(callback, result, session.redactor, () -> collectArtifacts(session, result));
    }
    private void collectArtifacts(TestSession session, ITestResult result) {
        if (session.browser == null || session.artifactsCollected) return;
        try {
            session.browser.collect(artifacts, result.getMethod().getMethodName() + "-" + session.artifactId, true);
            session.artifactsCollected = true;
        } catch (RuntimeException failure) {
            log.warn("Unable to collect failure artifacts ({})", failure.getClass().getSimpleName());
        }
    }
    protected final LoginPage login() {
        TestSession session = current.get();
        if (session.setupFailure != null) throw session.setupFailure;
        if (session.login == null) {
            BrowserSession browser = browserSession(session);
            session.login = new LoginPage(browser.newPage(), config, browser::protect,
                    () -> invalidatePrimaryLeasedAccount(session));
        }
        return session.login;
    }

    protected final GameBoardPage startSoloQuestViaApi(Credentials user, int questId, int cardKitId) {
        LoginPage loginPage = login();
        return new SoloGameApiScenario(config).open(loginPage.page(), user, questId, cardKitId,
                loginPage::protectPrivateInput);
    }

    /** Authenticates through UI once per account, then restores the in-memory session for functional tests. */
    protected final ChooseGameTypePage openAuthenticatedGame(Credentials user, Language language) {
        return openAuthenticatedGame(user, language, false);
    }

    /** Opens an independent authenticated context, used by the second player in protected-room flows. */
    protected final ChooseGameTypePage openAuthenticatedGameInNewContext(Credentials user, Language language) {
        return openAuthenticatedGame(user, language, true);
    }

    protected final ProtectedRoomScenario protectedRoomScenario(Language language) {
        return new ProtectedRoomScenario(config, () -> login().protectPrivateInput(),
                user -> openAuthenticatedGame(user, language),
                user -> openAuthenticatedGameInNewContext(user, language));
    }

    private ChooseGameTypePage openAuthenticatedGame(Credentials user, Language language, boolean independentContext) {
        TestSession session = current.get();
        if (session.setupFailure != null) throw session.setupFailure;
        BrowserSession browser = browserSession(session);
        String account = user.username();
        AuthSessionCache.CachedSession cached = AuthSessionCache.get(account);

        if (cached != null) {
            LoginPage restored = restoredLogin(browser, cached, independentContext, user);
            Page restoredPage = restored.page();
            restoredPage.navigate(config.game("step-one"));
            waitForAuthenticationOutcome(restored);
            if (restored.isLoginFormVisible()) {
                AuthSessionCache.invalidate(account);
                return performUiLogin(session, browser, restored, user, language);
            }
            ChooseGameTypePage game = new ChooseGameTypePage(restored.page(), config, browser::protect,
                    languageFrom(restored.page()), () -> AuthSessionCache.invalidate(account));
            game.waitUntilReady();
            game.selectLanguage(language);
            return game;
        }

        LoginPage login = independentContext
                ? loginFor(browser.newPage(), browser, account)
                : login();
        return performUiLogin(session, browser, login, user, language);
    }

    private ChooseGameTypePage performUiLogin(TestSession session, BrowserSession browser, LoginPage login,
                                               Credentials user, Language language) {
        login.open();
        login.selectLanguage(language);
        ChooseGameTypePage game = login.login(user);
        AuthSessionCache.put(user.username(), browser.snapshot(game.page()));
        return game;
    }

    private LoginPage restoredLogin(BrowserSession browser, AuthSessionCache.CachedSession cached,
                                    boolean independentContext, Credentials user) {
        Page page = browser.newPage(cached);
        LoginPage pageLogin = loginFor(page, browser, user.username());
        if (!independentContext) current.get().login = pageLogin;
        return pageLogin;
    }

    private LoginPage loginFor(com.microsoft.playwright.Page page, BrowserSession browser, String account) {
        return new LoginPage(page, config, browser::protect, () -> AuthSessionCache.invalidate(account));
    }

    private Language languageFrom(com.microsoft.playwright.Page page) {
        return new expert.nbt.nutrimind.components.LanguageSwitcher(page).currentLanguage();
    }

    private void waitForAuthenticationOutcome(LoginPage login) {
        List<Locator> gameHeadings = Language.supported().stream()
                .map(language -> new expert.nbt.nutrimind.i18n.UiText(language)
                        .text("app.stenOne.txtTitle"))
                .map(text -> login.page().getByText(text, new Page.GetByTextOptions().setExact(true)))
                .toList();
        login.page().waitForCondition(() -> login.isLoginFormVisible()
                || gameHeadings.stream().anyMatch(Locator::isVisible));
    }

    private BrowserSession browserSession(TestSession session) {
        if (session.browser == null) {
            session.browser = new BrowserSession(config, session.restoreGoogleAuthentication, session.redactor);
            session.browser.start();
        }
        return session.browser;
    }

    private void invalidatePrimaryLeasedAccount(TestSession session) {
        if (!session.lease.isEmpty()) AuthSessionCache.invalidate(session.lease.get(0).rawUsername());
    }

    @DataProvider(name = "primaryUser")
    protected final Object[][] primaryUser() {
        return new Object[][]{{Credentials.role("primary")}};
    }

    @DataProvider(name = "secondaryUser")
    protected final Object[][] secondaryUser() {
        return new Object[][]{{Credentials.role("secondary")}};
    }

    @BeforeMethod(alwaysRun = true)
    public void newSession(Method method, Object[] parameters) {
        TestSession session = new TestSession();
        current.set(session);
        RoomCleanup.beginInvocation();
        session.redactor = new SecretRedactor(config.users(), config.redactionValues());
        SecretSanitizingListener.setSnapshot(session.redactor);
        session.restoreGoogleAuthentication = Arrays.asList(method.getAnnotation(Test.class).groups()).contains("google");
        if (session.restoreGoogleAuthentication) {
            try {
                if (!config.hasGoogleAuthenticationState()) {
                    session.setupFailure = new SkipException(
                            "Create the Google authentication state with GoogleAuthenticationStateSetupTest before Smoke - 9");
                    return;
                }
            } catch (IllegalStateException invalidState) {
                session.setupFailure = invalidState;
                return;
            }
        }
        List<Credentials> roles = Arrays.stream(parameters).filter(Credentials.class::isInstance)
                .map(Credentials.class::cast).toList();
        try {
            session.lease = accounts.acquire(roles.size());
        } catch (SkipException missing) {
            session.setupFailure = missing;
            return;
        }
        for (int i = 0; i < roles.size(); i++) roles.get(i).bind(session.lease.get(i));
        log.info("START {}.{}", getClass().getSimpleName(), method.getName());
    }
    @AfterSuite(alwaysRun = true)
    public void closeBrowserWorkers() {
        AuthSessionCache.clearAll();
        BrowserSession.closeWorkers();
    }

    @AfterMethod(alwaysRun = true)
    public void finishSession(ITestResult result) {
        TestSession session = current.get();
        if (session == null) return;
        String name = result.getMethod().getMethodName();
        String alias = Arrays.stream(result.getParameters()).filter(Credentials.class::isInstance)
                .map(Object::toString).findFirst().orElse("default");
        try {
            String status = result.isSuccess() ? "PASS" : result.getStatus() == ITestResult.SKIP ? "SKIP" : "FAIL";
            log.info("{} {} [{}] ({} ms)", status, name, alias, result.getEndMillis() - result.getStartMillis());
            if (session.browser != null && !session.artifactsCollected) session.browser.finish(artifacts,
                    name + "-" + alias + "-" + java.util.UUID.randomUUID(), !result.isSuccess());
        } finally {
            try { if (session.browser != null) session.browser.close(); }
            finally {
                accounts.release(session.lease);
                SecretSanitizingListener.clearSnapshot();
                RoomCleanup.endInvocation();
                current.remove();
            }
        }
    }
}
