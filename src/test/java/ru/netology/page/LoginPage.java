package ru.netology.page;

import com.codeborne.selenide.SelenideElement;
import org.openqa.selenium.Keys;
import ru.netology.data.DataHelper;

import static com.codeborne.selenide.Condition.hidden;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;

public class LoginPage {

    private final SelenideElement loginField =
            $("[data-test-id='login'] input");

    private final SelenideElement passwordField =
            $("[data-test-id='password'] input");

    private final SelenideElement loginButton =
            $("[data-test-id='action-login']");

    private final SelenideElement errorNotification =
            $("[data-test-id='error-notification']");

    /**
     * Заполняет форму и отправляет её. Используется для неуспешного входа.
     */
    public void login(DataHelper.AuthInfo info) {
        clearFields();
        loginField.setValue(info.getLogin());
        passwordField.setValue(info.getPassword());
        loginButton.click();
    }

    /**
     * Успешный вход: должен перевести на страницу подтверждения кода.
     */
    public VerificationPage validLogin(DataHelper.AuthInfo info) {
        login(info);
        return new VerificationPage();
    }

    /**
     * Проверяет, что показано уведомление об ошибке с ожидаемым текстом.
     */
    public void verifyErrorNotification(String expectedText) {
        errorNotification
                .shouldBe(visible)
                .shouldHave(text(expectedText));
    }

    /**
     * Закрывает уведомление об ошибке, чтобы следующая попытка входа
     * проверялась по новому уведомлению.
     */
    public void closeErrorNotification() {
        errorNotification.find(".notification__closer").click();
        errorNotification.shouldBe(hidden);
    }

    private void clearFields() {
        loginField.click();
        loginField.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        passwordField.click();
        passwordField.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
    }
}
