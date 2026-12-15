package ru.netology.data;

import com.github.javafaker.Faker;

import java.util.Locale;

public class DataHelper {

    private static final Faker FAKER = new Faker(new Locale("en"));

    private DataHelper() {
    }

    public static class AuthInfo {
        private final String login;
        private final String password;

        public AuthInfo(String login, String password) {
            this.login = login;
            this.password = password;
        }

        public String getLogin() {
            return login;
        }

        public String getPassword() {
            return password;
        }

        @Override
        public String toString() {
            return "AuthInfo{login='" + login + "'}";
        }
    }

    /**
     * Валидный пользователь из демо-данных SUT.
     */
    public static AuthInfo getValidAuthInfo() {
        return new AuthInfo("vasya", "qwerty123");
    }

    /**
     * Второй валидный пользователь из демо-данных SUT.
     */
    public static AuthInfo getSecondValidAuthInfo() {
        return new AuthInfo("petya", "123qwerty");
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
     * Случайный пользователь, которого нет в базе данных.
     */
    public static AuthInfo generateRandomUser() {
        return new AuthInfo(
                FAKER.name().username(),
                FAKER.internet().password()
        );
    }

    /**
     * Гарантированно неверный код подтверждения.
     */
    public static String getInvalidVerificationCode() {
        return "000000";
    }
}
