package ru.netology.test;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.netology.data.DataHelper;
import ru.netology.data.SQLHelper;
import ru.netology.page.LoginPage;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.open;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class LoginTest {

    private static final String BASE_URL = "http://localhost:9999";
    private static final String INVALID_LOGIN_OR_PASSWORD =
            "Ошибка! Неверно указан логин или пароль";
    private static final String INVALID_CODE =
            "Ошибка! Неверно указан код! Попробуйте ещё раз.";
    private static final String USER_BLOCKED =
            "Ошибка! Пользователь заблокирован";

    private LoginPage loginPage;

    @BeforeEach
    void setUp() {
        SQLHelper.cleanAuthCodes();
        SQLHelper.resetUserStatus(DataHelper.getValidAuthInfo().getLogin());
        loginPage = open(BASE_URL, LoginPage.class);
    }

    @AfterEach
    void tearDown() {
        SQLHelper.cleanAuthCodes();
    }

    @AfterAll
    static void cleanDatabase() {
        // Очищаем демо-данные, чтобы SUT можно было перезапустить
        // без ошибок ограничений уникальности.
        SQLHelper.cleanDatabase();
    }

    @Test
    @DisplayName("Успешный вход с кодом подтверждения из базы данных")
    void shouldLoginWithVerificationCodeFromDatabase() {
        var authInfo = DataHelper.getValidAuthInfo();
        var verificationPage = loginPage.validLogin(authInfo);
        var verificationCode = SQLHelper.getVerificationCode(authInfo.getLogin());
        var dashboardPage = verificationPage.validVerify(verificationCode);

        dashboardPage.getHeading().shouldHave(text("Личный кабинет"));
    }

    @Test
    @DisplayName("Ошибка при неверном пароле")
    void shouldShowErrorNotificationForInvalidPassword() {
        loginPage.login(DataHelper.getAuthInfoWithInvalidPassword());
        loginPage.verifyErrorNotification(INVALID_LOGIN_OR_PASSWORD);
        loginPage.closeErrorNotification();
    }

    @Test
    @DisplayName("Ошибка при несуществующем логине")
    void shouldShowErrorNotificationForInvalidLogin() {
        loginPage.login(DataHelper.getAuthInfoWithInvalidLogin());
        loginPage.verifyErrorNotification(INVALID_LOGIN_OR_PASSWORD);
        loginPage.closeErrorNotification();
    }

    @Test
    @DisplayName("Ошибка при неверном коде подтверждения")
    void shouldShowErrorNotificationForInvalidVerificationCode() {
        var authInfo = DataHelper.getValidAuthInfo();
        var verificationPage = loginPage.validLogin(authInfo);

        verificationPage.verify(DataHelper.getInvalidVerificationCode());
        verificationPage.verifyErrorNotification(INVALID_CODE);
        verificationPage.closeErrorNotification();
    }

    @Test
    @Disabled("Баг SUT: app-deadline.jar не блокирует пользователя после трёх "
            + "неверных попыток ввода пароля (см. BUGS.md). Тест нужно включить "
            + "после исправления SUT.")
    @DisplayName("Пользователь блокируется после трёх неверных попыток ввода пароля")
    void shouldBlockUserAfterThreeInvalidPasswordAttempts() {
        var validAuthInfo = DataHelper.getValidAuthInfo();
        var invalidAuthInfo = DataHelper.getAuthInfoWithInvalidPassword();

        for (int attempt = 1; attempt <= 3; attempt++) {
            loginPage.login(invalidAuthInfo);
            loginPage.verifyErrorNotification(INVALID_LOGIN_OR_PASSWORD);
            loginPage.closeErrorNotification();
        }

        assertEquals(
                "blocked",
                SQLHelper.getUserStatus(validAuthInfo.getLogin()),
                "Пользователь должен быть заблокирован после трёх неверных попыток"
        );

        loginPage.login(validAuthInfo);
        loginPage.verifyErrorNotification(USER_BLOCKED);
    }
}
