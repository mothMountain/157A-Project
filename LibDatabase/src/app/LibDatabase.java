package app;

import java.sql.*;


public class LibDatabase {
	private static final String HOST_URL = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME = "mydb";
    
    
	public static void main(String[] args) {
		
        String user = "mydbuser";
        String password = "mydbpass";
        
        /* Runs deletion command at the start so we have a fresh db each time we run */
        
        String sql = "DROP TABLE IF EXISTS users";

        try (Connection conn = DriverManager.getConnection(HOST_URL + DB_NAME, user, password);
        		Statement stmt = conn.createStatement()) {
        	
        	stmt.executeUpdate(sql);
            System.out.println("Table deleted successfully.");
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        /* temp table building command to test code */
       
        try (Connection conn = DriverManager.getConnection(HOST_URL + DB_NAME, user, password);
                Statement stmt = conn.createStatement()) {

               String createTableSql = """
                   CREATE TABLE IF NOT EXISTS users (
                       id INT AUTO_INCREMENT PRIMARY KEY,
                       username VARCHAR(50) NOT NULL UNIQUE,
                       email VARCHAR(100) NOT NULL,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                   )
                   """;
               stmt.executeUpdate(createTableSql);
               System.out.println("Table 'users' created successfully.");

           } catch (SQLException e) {
               System.err.println("Failed to create table: " + e.getMessage());
           }
    }
}
