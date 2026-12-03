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
            "BookCopy",
            "BookAuthor",
            "Employees",
            "Authors",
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
            CREATE TABLE Authors (
                AuthorID INT AUTO_INCREMENT PRIMARY KEY,
                FirstName VARCHAR(50) NOT NULL,
                LastName VARCHAR(50) NOT NULL,
                Bio VARCHAR(500) NOT NULL
            )
            """,
            """
            CREATE TABLE Books (
                BookID INT AUTO_INCREMENT PRIMARY KEY,
                Title VARCHAR(150) NOT NULL,
                Genre VARCHAR(50) NOT NULL,
                ISBN VARCHAR(20) NOT NULL UNIQUE
            )
            """,
            """
            CREATE TABLE BookAuthor (
                AuthorID INT NOT NULL,
                BookID INT NOT NULL,
                PRIMARY KEY (AuthorID, BookID),
                FOREIGN KEY (AuthorID) REFERENCES Authors(AuthorID),
                FOREIGN KEY (BookID) REFERENCES Books(BookID)
            )
            """,
            """
            CREATE TABLE Branch (
                BranchID INT AUTO_INCREMENT PRIMARY KEY,
                Address VARCHAR(200) NOT NULL,
                Name VARCHAR(100) NOT NULL,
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
            CREATE TABLE BookCopy (
                CopyID INT AUTO_INCREMENT PRIMARY KEY,
                BookID INT NOT NULL,
                BranchID INT NOT NULL,
                FOREIGN KEY (BookID) REFERENCES Books(BookID),
                FOREIGN KEY (BranchID) REFERENCES Branch(BranchID)
            )
            """,
            """
            CREATE TABLE BorrowRecords (
                RecordID INT AUTO_INCREMENT PRIMARY KEY,
                MemberID INT NOT NULL,
                CopyID INT NOT NULL,
                CheckoutBranchID INT NOT NULL,
                ReturnBranchID INT NOT NULL,
                BorrowTime TIME NOT NULL,
                CheckoutDate DATE NOT NULL,
                FOREIGN KEY (MemberID) REFERENCES Members(MemberID),
                FOREIGN KEY (CopyID) REFERENCES BookCopy(CopyID),
                FOREIGN KEY (CheckoutBranchID) REFERENCES Branch(BranchID),
                FOREIGN KEY (ReturnBranchID) REFERENCES Branch(BranchID)
            )
            """,
            """
            CREATE TABLE Fines (
                FineID INT AUTO_INCREMENT PRIMARY KEY,
                RecordID INT NOT NULL,
                FineType VARCHAR(50) NOT NULL,
                Amount DECIMAL(8, 2) NOT NULL,
                PaidStatus BOOLEAN NOT NULL,
                PaymentDate DATE NOT NULL,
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
        insertAuthors(conn);
        insertBooks(conn);
        insertBookAuthors(conn);
        insertBranches(conn);
        insertMembers(conn);
        insertBookCopies(conn);
        insertBorrowRecords(conn);
        insertFines(conn);
    }

    private static void insertAuthors(Connection conn) throws SQLException {
        String sql = "INSERT INTO Authors (FirstName, LastName, Bio) VALUES (?, ?, ?)";
        String[][] rows = {
            {"Abraham", "Silberschatz", "Professor of Computer Science and database systems author."},
            {"Robert", "Martin", "Software engineer and author focused on clean code practices."},
            {"Martin", "Kleppmann", "Researcher and author of distributed systems literature."}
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

    private static void insertBooks(Connection conn) throws SQLException {
        String sql = "INSERT INTO Books (Title, Genre, ISBN) VALUES (?, ?, ?)";
        String[][] rows = {
            {"Database System Concepts", "Computer Science", "978-0078022159"},
            {"Clean Code", "Software Engineering", "978-0132350884"},
            {"Designing Data-Intensive Applications", "Databases", "978-1449373320"}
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

    private static void insertBookAuthors(Connection conn) throws SQLException {
        String sql = "INSERT INTO BookAuthor (AuthorID, BookID) VALUES (?, ?)";
        int[][] rows = {
            {1, 1},
            {2, 2},
            {3, 3}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int[] r : rows) {
                ps.setInt(1, r[0]);
                ps.setInt(2, r[1]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertBranches(Connection conn) throws SQLException {
        String sql = "INSERT INTO Branch (Address, Name, Phone) VALUES (?, ?, ?)";
        String[][] rows = {
            {"100 Main St, San Jose, CA", "Central Library", "408-555-0101"},
            {"250 Alum Rock Ave, San Jose, CA", "Eastside Branch", "408-555-0102"},
            {"1600 Saratoga Ave, San Jose, CA", "Westgate Branch", "408-555-0103"}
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

    private static void insertBookCopies(Connection conn) throws SQLException {
        String sql = "INSERT INTO BookCopy (BookID, BranchID) VALUES (?, ?)";
        int[][] rows = {
            {1, 1},
            {2, 2},
            {3, 3}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int[] r : rows) {
                ps.setInt(1, r[0]);
                ps.setInt(2, r[1]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertBorrowRecords(Connection conn) throws SQLException {
        String sql = "INSERT INTO BorrowRecords (MemberID, CopyID, CheckoutBranchID, ReturnBranchID, BorrowTime, CheckoutDate) VALUES (?, ?, ?, ?, ?, ?)";
        Object[][] rows = {
            {1, 1, 1, 1, Time.valueOf("10:15:00"), Date.valueOf("2026-11-10")},
            {2, 2, 2, 1, Time.valueOf("14:30:00"), Date.valueOf("2026-11-15")},
            {3, 3, 3, 3, Time.valueOf("16:45:00"), Date.valueOf("2026-11-20")}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] r : rows) {
                ps.setInt(1, (int) r[0]);
                ps.setInt(2, (int) r[1]);
                ps.setInt(3, (int) r[2]);
                ps.setInt(4, (int) r[3]);
                ps.setTime(5, (Time) r[4]);
                ps.setDate(6, (Date) r[5]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertFines(Connection conn) throws SQLException {
        String sql = "INSERT INTO Fines (RecordID, FineType, Amount, PaidStatus, PaymentDate) VALUES (?, ?, ?, ?, ?)";
        Object[][] rows = {
            {1, "Overdue", new BigDecimal("4.50"), true, Date.valueOf("2026-11-25")},
            {2, "Book Damage", new BigDecimal("12.00"), false, Date.valueOf("1970-01-01")}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] r : rows) {
                ps.setInt(1, (int) r[0]);
                ps.setString(2, (String) r[1]);
                ps.setBigDecimal(3, (BigDecimal) r[2]);
                ps.setBoolean(4, (boolean) r[3]);
                ps.setDate(5, (Date) r[4]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
