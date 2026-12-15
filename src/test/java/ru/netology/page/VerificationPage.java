package ru.netology.page;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.hidden;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;

public class VerificationPage {

    private final SelenideElement codeField =
            $("[data-test-id='code'] input");

    private final SelenideElement verifyButton =
            $("[data-test-id='action-verify']");

    private final SelenideElement errorNotification =
            $("[data-test-id='error-notification']");

    public VerificationPage() {
        codeField.shouldBe(visible);
    }

    /**
     * Вводит код подтверждения и переходит в личный кабинет.
     */
    public DashboardPage validVerify(String code) {
        verify(code);
        return new DashboardPage();
    }

    /**
     * Ввод кода без ожидания успешного перехода (для негативных проверок).
     */
    public void verify(String code) {
        codeField.setValue(code);
        verifyButton.click();
    }

    public void verifyErrorNotification(String expectedText) {
        errorNotification
                .shouldBe(visible)
                .shouldHave(text(expectedText));
    }

    public void closeErrorNotification() {
        errorNotification.find(".notification__closer").click();
        errorNotification.shouldBe(hidden);
    }
}
