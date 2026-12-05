package fitur;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Small helper that hands out database connections for the web layer.
 * Always use it with try-with-resources so the connection gets closed.
 *
 * Credentials mirror kelas.JDBC. Change them here if your MySQL setup differs.
 */
public final class Db {

    private static final String URL = "jdbc:mysql://localhost:3306/employee_management_system"
            + "?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private Db() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
