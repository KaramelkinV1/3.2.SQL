package ru.netology.data;

import com.github.javafaker.Faker;
import lombok.Value;

import java.util.Locale;

public class DataHelper {

    private static final Faker FAKER = new Faker(new Locale("en"));

    private DataHelper() {
    }

    @Value
    public static class AuthInfo {
        String login;
        String password;
    }

    /**
     * Валидный пользователь из демо-данных SUT.
     */
    public static AuthInfo getValidAuthInfo() {
        return new AuthInfo("vasya", "qwerty123");
    }

    /**
     * Существующий логин с гарантированно неверным паролем.
     */
    public static AuthInfo getAuthInfoWithInvalidPassword() {
        return new AuthInfo("vasya", "invalid-password");
    }

    /**
     * Несуществующий логин с валидным паролем.
     */
    public static AuthInfo getAuthInfoWithInvalidLogin() {
        return new AuthInfo(FAKER.name().username(), "qwerty123");
    }

    /**
     * Гарантированно неверный код подтверждения.
     */
    public static String getInvalidVerificationCode() {
        return "000000";
    }
}
