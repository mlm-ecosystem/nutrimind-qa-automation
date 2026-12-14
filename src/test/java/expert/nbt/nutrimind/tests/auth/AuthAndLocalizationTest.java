package expert.nbt.nutrimind.tests.auth;

import expert.nbt.nutrimind.tests.BaseTest;

import expert.nbt.nutrimind.pages.game.ChooseGameTypePage;
import expert.nbt.nutrimind.pages.auth.LoginPage;
import expert.nbt.nutrimind.pages.auth.RecoveryPage;
import expert.nbt.nutrimind.pages.auth.RegistrationPage;

import expert.nbt.nutrimind.config.Credentials;
import expert.nbt.nutrimind.i18n.Language;
import expert.nbt.nutrimind.support.UiAssertions;
import io.qameta.allure.*;
import java.util.regex.Pattern;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

@Epic("NutriMind")
@Feature("Smoke")
@Severity(SeverityLevel.CRITICAL)
public final class AuthAndLocalizationTest extends BaseTest {

    @Test(groups = "smoke", description = "Smoke - 1: Смена языка интерфейса")
    public void changeInterfaceLanguage() {
        String[][] translations = {
                {"RU", "Трансформационная игра"},
                {"UK", "Трансформаційна гра"},
                {"EN", "Transformation game"}
        };
        login().open();
        login().selectLanguage(Language.UK);
        for (String[] expected : translations) {
            login().selectLanguage(expected[0]);
            UiAssertions.visible(login().title(), "the login title is visible in " + expected[0]);
            UiAssertions.text(login().subtitle(), expected[1], "the subtitle is translated to " + expected[1]);
        }
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 3: Авторизация с валидными учетными данными")
    public void loginWithValidCredentials(Credentials user) {
        login().open();
        login().selectLanguage(Language.EN);
        ChooseGameTypePage game = login().login(user);
        UiAssertions.urlAllowingQuery(game.page(), config.game("step-one"), "successful login opens the game-type selection page");
        UiAssertions.text(game.heading(), "Choose a game type", "the game-type selection heading is displayed");
        UiAssertions.texts(game.gameOptions(), new String[]{"Play solo", "Play in a team"}, "both game-type options are displayed");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 4: Авторизации с некорректным паролем и валидный email")
    public void rejectInvalidPassword(Credentials user) {
        login().open();
        login().selectLanguage(Language.EN);
        login().submitCredentials(new Credentials("invalid-password", user.username(), "invalid-password"));
        UiAssertions.visible(login().loginError(), "an authentication error is displayed for an invalid password");
        UiAssertions.urlAllowingQuery(login().page(), config.game(""), "the user remains on the login page after an invalid password");
        login().openProtectedRoute();
        UiAssertions.urlAllowingQuery(login().page(), config.game(""), "a protected page remains unavailable after an invalid password");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 5: Авторизации с валидным паролем и невалидным email")
    public void rejectInvalidEmail(Credentials user) {
        login().open();
        login().selectLanguage(Language.EN);
        login().submitCredentials(new Credentials("invalid-email", "invalid@test.com", user.password()));
        UiAssertions.visible(login().loginError(), "an authentication error is displayed for an invalid email");
        UiAssertions.urlAllowingQuery(login().page(), config.game(""), "the user remains on the login page after an invalid email");
        login().openProtectedRoute();
        UiAssertions.urlAllowingQuery(login().page(), config.game(""), "a protected page remains unavailable after an invalid email");
    }

    @Test(groups = "smoke", dataProvider = "primaryUser", description = "Smoke - 6: Выход из авторизованной сессии")
    public void logoutFromAuthenticatedSession(Credentials user) {
        String loginUrl = config.game("");
        login().open();
        login().selectLanguage(Language.EN);
        ChooseGameTypePage game = login().login(user);
        game.openLogoutDialog();
        UiAssertions.containsText(game.logoutDialog(), "Are you sure you want to logout?", "the logout confirmation is displayed");
        LoginPage signedOut = game.confirmLogout();
        UiAssertions.urlAllowingQuery(signedOut.page(), loginUrl, "the user returns to the login page after confirming logout");
        signedOut.openProtectedRoute();
        UiAssertions.urlAllowingQuery(signedOut.page(), loginUrl, "a protected page is unavailable after logout");
    }

    @Test(groups = "smoke", description = "Smoke - 7: Открытие страницы регистрации")
    public void openRegistrationPage() {
        login().open();
        login().selectLanguage(Language.EN);
        RegistrationPage registration = login().openRegistration();
        UiAssertions.url(registration.page(), Pattern.compile("^https?://[^/?#]+/en/signup(?:\\?.*)?$"), "the registration page opens");
        UiAssertions.text(registration.heading(), "Signup", "the registration heading is displayed");
        UiAssertions.count(registration.formControls(), 4, "the registration form has four controls");
    }

    @Test(groups = "smoke", description = "Smoke - 8: Открытие страницы восстановления пароля")
    public void openPasswordRecoveryPage() {
        login().open();
        login().selectLanguage(Language.EN);
        RecoveryPage recovery = login().openRecovery();
        recovery.openPasswordReset();
        UiAssertions.url(recovery.page(), Pattern.compile("^https?://[^/?#]+/en/request-password-reset(?:\\?.*)?$"), "the password-recovery page opens");
        UiAssertions.text(recovery.heading(), "Request password reset", "the password-recovery heading is displayed");
        UiAssertions.count(recovery.formControls(), 2, "the password-recovery form has two controls");
    }

    @Test(groups = {"smoke", "google"}, description = "Smoke - 9: Авторизация с помощью Google")
    public void loginWithGoogle() {
        ChooseGameTypePage game = login().openAuthenticatedGame();
        UiAssertions.urlAllowingQuery(game.page(), config.game("step-one"), "Google login opens the game-type selection page");
        UiAssertions.text(game.heading(), "Choose a game type", "the game-type selection heading is displayed after Google login");
    }

    @Test(groups = "smoke", description = "Smoke - 38: Функциональность иконки показать/скрыть пароль")
    public void togglePasswordVisibility() {
        String password = "Password1!";
        login().open();
        login().selectLanguage(Language.EN);
        login().protectPrivateInput();
        login().password().fill(password);
        UiAssertions.attribute(login().password(), "type", "password", "the password is initially hidden");
        login().togglePasswordVisibility();
        UiAssertions.attribute(login().password(), "type", "text", "the password is visible after clicking the icon");
        login().togglePasswordVisibility();
        UiAssertions.attribute(login().password(), "type", "password", "the password is hidden after clicking the icon again");
    }
}
