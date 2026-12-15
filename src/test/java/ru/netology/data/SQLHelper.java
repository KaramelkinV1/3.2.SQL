package ru.netology.data;

import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.ScalarHandler;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Утилитный класс для работы с базой данных через Apache DBUtils.
 */
public class SQLHelper {

    private static final String DB_URL = System.getProperty(
            "db.url", "jdbc:mysql://localhost:3306/app");
    private static final String DB_USER = System.getProperty("db.user", "app");
    private static final String DB_PASSWORD = System.getProperty("db.password", "pass");

    private static final QueryRunner RUNNER = new QueryRunner();

    private SQLHelper() {
    }

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    /**
     * Возвращает последний код подтверждения пользователя из таблицы auth_codes.
     */
    public static String getVerificationCode(String login) {
        var sql = "SELECT code FROM auth_codes "
                + "WHERE user_id = (SELECT id FROM users WHERE login = ?) "
                + "ORDER BY created DESC LIMIT 1";

        try (var conn = getConnection()) {
            return RUNNER.query(conn, sql, new ScalarHandler<>(), login);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Возвращает статус пользователя из таблицы users.
     */
    public static String getUserStatus(String login) {
        var sql = "SELECT status FROM users WHERE login = ?";

        try (var conn = getConnection()) {
            return RUNNER.query(conn, sql, new ScalarHandler<>(), login);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Возвращает пользователя в активное состояние (используется в подготовке тестов).
     */
    public static void resetUserStatus(String login) {
        var sql = "UPDATE users SET status = 'active' WHERE login = ?";

        try (var conn = getConnection()) {
            RUNNER.update(conn, sql, login);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Удаляет коды подтверждения (используется между тестами).
     */
    public static void cleanAuthCodes() {
        try (var conn = getConnection()) {
            RUNNER.execute(conn, "DELETE FROM auth_codes");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Полностью очищает базу данных от демо-данных SUT,
     * чтобы SUT можно было запустить повторно без ошибок уникальности.
     */
    public static void cleanDatabase() {
        try (var conn = getConnection()) {
            RUNNER.execute(conn, "DELETE FROM card_transactions");
            RUNNER.execute(conn, "DELETE FROM cards");
            RUNNER.execute(conn, "DELETE FROM auth_codes");
            RUNNER.execute(conn, "DELETE FROM users");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
