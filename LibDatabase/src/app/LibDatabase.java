package app;

import db.DatabaseSetup;
import ui.LibGUI;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import javax.swing.SwingUtilities;

/**
 * Application entry point: resets/seeds the database and launches the Swing GUI.
 */
public class LibDatabase {
    private static final String HOST_URL = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME = "mydb";

    public static void main(String[] args) {
        // Database credentials for initial JDBC connection
        String user = "mydbuser";
        String password = "mydbpass";

        // Connect to MySQL and reset/seed tables on startup
        try (Connection conn = DriverManager.getConnection(HOST_URL + DB_NAME, user, password)) {
            DatabaseSetup.resetAndSeed(conn);
            System.out.println("Database reset and seeded successfully.");
        } catch (SQLException e) {
            System.err.println("Database setup failed: " + e.getMessage());
            e.printStackTrace();
        }
        
        // Launch the Swing frontend on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            LibGUI app = new LibGUI();
            app.setVisible(true);
        });
    }
}
