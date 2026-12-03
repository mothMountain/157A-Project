package app;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;

/**
 * Handles resetting, creating, and seeding the Multi-Branch Library database.
 */
public class DatabaseSetup {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/mydb?serverTimezone=UTC";
    private static final String DB_USER = "mydbuser";
    private static final String DB_PASS = "mydbpass";

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            resetAndSeed(conn);
            System.out.println("Database reset and seeded successfully.");
        } catch (SQLException e) {
            System.err.println("Database setup failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Drops existing tables, recreates the schema, and inserts example data.
     */
    public static void resetAndSeed(Connection conn) throws SQLException {
        dropTables(conn);
        createTables(conn);
        insertExampleData(conn);
    }

    /**
     * Drops tables in reverse foreign-key order so the schema starts fresh.
     */
    public static void dropTables(Connection conn) throws SQLException {
        String[] tables = {
            "Fines",
            "BorrowRecords",
            "Employees",
            "Books",
            "Members",
            "Branch",
            "users"
        };

        try (Statement stmt = conn.createStatement()) {
            for (String table : tables) {
                stmt.executeUpdate("DROP TABLE IF EXISTS " + table);
            }
        }
    }

    /**
     * Creates all library tables with NOT NULL constraints and foreign keys.
     */
    public static void createTables(Connection conn) throws SQLException {
        String[] ddlStatements = {
            """
            CREATE TABLE Branch (
                BranchID INT AUTO_INCREMENT PRIMARY KEY,
                Name VARCHAR(100) NOT NULL,
                Address VARCHAR(200) NOT NULL,
                Phone VARCHAR(20) NOT NULL
            )
            """,
            """
            CREATE TABLE Members (
                MemberID INT AUTO_INCREMENT PRIMARY KEY,
                Name VARCHAR(100) NOT NULL,
                Contact VARCHAR(100) NOT NULL
            )
            """,
            """
            CREATE TABLE Books (
                BookID INT AUTO_INCREMENT PRIMARY KEY,
                BranchID INT NOT NULL,
                Title VARCHAR(150) NOT NULL,
                Author VARCHAR(100) NOT NULL,
                Genre VARCHAR(50) NOT NULL,
                FOREIGN KEY (BranchID) REFERENCES Branch(BranchID)
            )
            """,
            """
            CREATE TABLE Employees (
                EmployeeID INT AUTO_INCREMENT PRIMARY KEY,
                BranchID INT NOT NULL,
                Name VARCHAR(100) NOT NULL,
                WorkHours INT NOT NULL,
                Salary DECIMAL(10, 2) NOT NULL,
                FOREIGN KEY (BranchID) REFERENCES Branch(BranchID)
            )
            """,
            """
            CREATE TABLE BorrowRecords (
                RecordID INT AUTO_INCREMENT PRIMARY KEY,
                MemberID INT NOT NULL,
                BookID INT NOT NULL,
                BorrowTime TIME NOT NULL,
                CheckoutDate DATE NOT NULL,
                FOREIGN KEY (MemberID) REFERENCES Members(MemberID),
                FOREIGN KEY (BookID) REFERENCES Books(BookID)
            )
            """,
            """
            CREATE TABLE Fines (
                FineID INT AUTO_INCREMENT PRIMARY KEY,
                BookID INT NOT NULL,
                RecordID INT NOT NULL,
                FineType VARCHAR(50) NOT NULL,
                Amount DECIMAL(8, 2) NOT NULL,
                PaidStatus BOOLEAN NOT NULL,
                PaymentDate DATE NOT NULL,
                FOREIGN KEY (BookID) REFERENCES Books(BookID),
                FOREIGN KEY (RecordID) REFERENCES BorrowRecords(RecordID)
            )
            """
        };

        try (Statement stmt = conn.createStatement()) {
            for (String ddl : ddlStatements) {
                stmt.executeUpdate(ddl);
            }
        }
    }

    /**
     * Inserts starter example rows into all tables.
     */
    public static void insertExampleData(Connection conn) throws SQLException {
        insertBranches(conn);
        insertMembers(conn);
        insertBooks(conn);
        insertEmployees(conn);
        insertBorrowRecords(conn);
        insertFines(conn);
    }

    private static void insertBranches(Connection conn) throws SQLException {
        String sql = "INSERT INTO Branch (Name, Address, Phone) VALUES (?, ?, ?)";
        String[][] rows = {
            {"Central Library", "100 Main St, San Jose, CA", "408-555-0101"},
            {"Eastside Branch", "250 Alum Rock Ave, San Jose, CA", "408-555-0102"},
            {"Westgate Branch", "1600 Saratoga Ave, San Jose, CA", "408-555-0103"}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (String[] r : rows) {
                ps.setString(1, r[0]);
                ps.setString(2, r[1]);
                ps.setString(3, r[2]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertMembers(Connection conn) throws SQLException {
        String sql = "INSERT INTO Members (Name, Contact) VALUES (?, ?)";
        String[][] rows = {
            {"Alice Rivera", "alice.rivera@example.com"},
            {"Marcus Chen", "marcus.chen@example.com"},
            {"Priya Patel", "priya.patel@example.com"}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (String[] r : rows) {
                ps.setString(1, r[0]);
                ps.setString(2, r[1]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertBooks(Connection conn) throws SQLException {
        String sql = "INSERT INTO Books (BranchID, Title, Author, Genre) VALUES (?, ?, ?, ?)";
        Object[][] rows = {
            {1, "Database System Concepts", "Abraham Silberschatz", "Computer Science"},
            {1, "Clean Code", "Robert C. Martin", "Software Engineering"},
            {2, "The Pragmatic Programmer", "Andrew Hunt", "Software Engineering"},
            {3, "Designing Data-Intensive Applications", "Martin Kleppmann", "Databases"}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] r : rows) {
                ps.setInt(1, (int) r[0]);
                ps.setString(2, (String) r[1]);
                ps.setString(3, (String) r[2]);
                ps.setString(4, (String) r[3]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertEmployees(Connection conn) throws SQLException {
        String sql = "INSERT INTO Employees (BranchID, Name, WorkHours, Salary) VALUES (?, ?, ?, ?)";
        Object[][] rows = {
            {1, "Elena Gomez", 40, new BigDecimal("62000.00")},
            {2, "David Kim", 35, new BigDecimal("54000.00")},
            {3, "Hannah Brooks", 40, new BigDecimal("60000.00")}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] r : rows) {
                ps.setInt(1, (int) r[0]);
                ps.setString(2, (String) r[1]);
                ps.setInt(3, (int) r[2]);
                ps.setBigDecimal(4, (BigDecimal) r[3]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertBorrowRecords(Connection conn) throws SQLException {
        String sql = "INSERT INTO BorrowRecords (MemberID, BookID, BorrowTime, CheckoutDate) VALUES (?, ?, ?, ?)";
        Object[][] rows = {
            {1, 1, Time.valueOf("10:15:00"), Date.valueOf("2026-11-10")},
            {2, 2, Time.valueOf("14:30:00"), Date.valueOf("2026-11-15")},
            {3, 4, Time.valueOf("16:45:00"), Date.valueOf("2026-11-20")}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] r : rows) {
                ps.setInt(1, (int) r[0]);
                ps.setInt(2, (int) r[1]);
                ps.setTime(3, (Time) r[2]);
                ps.setDate(4, (Date) r[3]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertFines(Connection conn) throws SQLException {
        String sql = "INSERT INTO Fines (BookID, RecordID, FineType, Amount, PaidStatus, PaymentDate) VALUES (?, ?, ?, ?, ?, ?)";
        Object[][] rows = {
            {1, 1, "Overdue", new BigDecimal("4.50"), true, Date.valueOf("2026-11-25")},
            {2, 2, "Book Damage", new BigDecimal("12.00"), false, Date.valueOf("1970-01-01")}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] r : rows) {
                ps.setInt(1, (int) r[0]);
                ps.setInt(2, (int) r[1]);
                ps.setString(3, (String) r[2]);
                ps.setBigDecimal(4, (BigDecimal) r[3]);
                ps.setBoolean(5, (boolean) r[4]);
                ps.setDate(6, (Date) r[5]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
