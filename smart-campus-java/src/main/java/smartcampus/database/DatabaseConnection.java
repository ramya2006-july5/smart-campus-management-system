package smartcampus.database;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import smartcampus.util.CampusException;

/**
 * JDBC Connection manager for MySQL database 'smart_campus'.
 * Reads overrides from environment variables or optional 'db.properties'.
 */
public final class DatabaseConnection {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/smart_campus?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private static String url;
    private static String username;
    private static String password;

    static {
        loadConfig();
    }

    private DatabaseConnection() {
    }

    private static void loadConfig() {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream("db.properties")) {
            props.load(fis);
        } catch (IOException ignored) {
            // Optional local override file
        }

        url = firstNonEmpty(
                System.getenv("SMART_CAMPUS_DB_URL"),
                props.getProperty("db.url"),
                DEFAULT_URL
        );
        username = firstNonEmpty(
                System.getenv("SMART_CAMPUS_DB_USER"),
                props.getProperty("db.user"),
                DEFAULT_USER
        );
        password = firstNonNull(
                System.getenv("SMART_CAMPUS_DB_PASSWORD"),
                props.getProperty("db.password"),
                DEFAULT_PASSWORD
        );

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found on classpath: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws CampusException {
        try {
            return DriverManager.getConnection(url, username, password);
        } catch (SQLException e) {
            throw new CampusException(
                    "Database connection failed. Verify MySQL is running and credentials in db.properties are correct.",
                    e
            );
        }
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (Exception e) {
            return false;
        }
    }

    private static String firstNonEmpty(String a, String b, String fallback) {
        if (a != null && !a.isBlank()) return a;
        if (b != null && !b.isBlank()) return b;
        return fallback;
    }

    private static String firstNonNull(String a, String b, String fallback) {
        if (a != null) return a;
        if (b != null) return b;
        return fallback;
    }
}
