package app;

import java.sql.*;


public class LibDatabase {
	public static void main(String[] args) {
		String url = "jdbc:mysql://localhost:3306/mydb?serverTimezone=UTC";
        String user = "mydbuser";
        String password = "mydbpass";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            System.out.println("Connected to MySQL database.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
