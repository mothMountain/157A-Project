package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Provides JDBC connections to the local MySQL library database.
 */
public class DBConnection {
    // Database connection settings
    private static final String DB_URL = "jdbc:mysql://localhost:3306/mydb?serverTimezone=UTC";
    private static final String DB_USER = "mydbuser";
    private static final String DB_PASS = "mydbpass";

    // Opens and returns a new JDBC Connection for DAO operations
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }
}
