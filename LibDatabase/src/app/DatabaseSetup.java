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
                FOREIGN KEY (AuthorID) REFERENCES Authors(AuthorID) ON DELETE CASCADE,
                FOREIGN KEY (BookID) REFERENCES Books(BookID) ON DELETE CASCADE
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
                FOREIGN KEY (BookID) REFERENCES Books(BookID) ON DELETE CASCADE,
                FOREIGN KEY (BranchID) REFERENCES Branch(BranchID) ON DELETE CASCADE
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
                FOREIGN KEY (MemberID) REFERENCES Members(MemberID) ON DELETE CASCADE,
                FOREIGN KEY (CopyID) REFERENCES BookCopy(CopyID) ON DELETE CASCADE,
                FOREIGN KEY (CheckoutBranchID) REFERENCES Branch(BranchID) ON DELETE CASCADE,
                FOREIGN KEY (ReturnBranchID) REFERENCES Branch(BranchID) ON DELETE CASCADE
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
                FOREIGN KEY (RecordID) REFERENCES BorrowRecords(RecordID) ON DELETE CASCADE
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
            {"Martin", "Kleppmann", "Researcher and author of distributed systems literature."},
            {"Andrew", "Hunt", "Co-author of The Pragmatic Programmer and agile advocate."},
            {"Joshua", "Bloch", "Java architect and author of Effective Java."},
            {"Donald", "Knuth", "Computer scientist and author of The Art of Computer Programming."},
            {"Barbara", "Liskov", "Turing Award winner known for data abstraction and OOP."},
            {"Grace", "Hopper", "Computer scientist and pioneer of compiler design."},
            {"Leslie", "Lamport", "Computer scientist known for distributed systems and LaTeX."},
            {"Brian", "Kernighan", "Computer scientist and co-author of The C Programming Language."},
            {"Erich", "Gamma", "Software engineer and co-author of Design Patterns."},
            {"Eric", "Evans", "Author of Domain-Driven Design and software consultant."},
            {"Kent", "Beck", "Creator of Extreme Programming and test-driven development pioneer."},
            {"Kathy", "Sierra", "Programming instructor and co-creator of the Head First series."},
            {"Gayle", "McDowell", "Software engineer and author of Cracking the Coding Interview."}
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
            {"Designing Data-Intensive Applications", "Databases", "978-1449373320"},
            {"The Pragmatic Programmer", "Software Engineering", "978-0135957059"},
            {"Effective Java", "Programming", "978-0134685991"},
            {"The Art of Computer Programming", "Algorithms", "978-0201896831"},
            {"Program Development in Java", "Programming", "978-0201657685"},
            {"Introduction to Algorithms", "Algorithms", "978-0262046305"},
            {"Specifying Systems", "Distributed Systems", "978-0321143068"},
            {"The C Programming Language", "Programming", "978-0131103627"},
            {"Design Patterns", "Software Engineering", "978-0201633610"},
            {"Domain-Driven Design", "Software Architecture", "978-0321125217"},
            {"Test Driven Development", "Software Engineering", "978-0321146533"},
            {"Head First Java", "Programming", "978-1491910771"},
            {"Cracking the Coding Interview", "Career", "978-0984782857"}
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
            {1, 1}, {2, 2}, {3, 3}, {4, 4}, {5, 5},
            {6, 6}, {7, 7}, {8, 8}, {9, 9}, {10, 10},
            {11, 11}, {12, 12}, {13, 13}, {14, 14}, {15, 15}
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
            {"1600 Saratoga Ave, San Jose, CA", "Westgate Branch", "408-555-0103"},
            {"1500 Berryessa Rd, San Jose, CA", "Berryessa Branch", "408-555-0104"},
            {"3700 Pearl Ave, San Jose, CA", "Pearl Avenue Branch", "408-555-0105"},
            {"1595 E Santa Clara St, San Jose, CA", "Biblioteca Latinoamericana", "408-555-0106"},
            {"5495 Snug Harbor Dr, San Jose, CA", "Almaden Branch", "408-555-0107"},
            {"13800 Blossom Hill Rd, San Jose, CA", "Cambrian Branch", "408-555-0108"},
            {"2195 Tully Rd, San Jose, CA", "Tully Community Branch", "408-555-0109"},
            {"474 S 1st St, San Jose, CA", "Dr. Martin Luther King Jr. Annex", "408-555-0110"},
            {"1080 N 7th St, San Jose, CA", "Joyce Ellington Branch", "408-555-0111"},
            {"7100 Monterey Rd, San Jose, CA", "Edenvale Branch", "408-555-0112"},
            {"2600 Ocala Ave, San Jose, CA", "Hillview Branch", "408-555-0113"},
            {"3600 Seven Trees Blvd, San Jose, CA", "Seven Trees Branch", "408-555-0114"},
            {"6934 Santa Teresa Blvd, San Jose, CA", "Santa Teresa Branch", "408-555-0115"}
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
            {"Priya Patel", "priya.patel@example.com"},
            {"Liam O'Connor", "liam.oconnor@example.com"},
            {"Sofia Martinez", "sofia.martinez@example.com"},
            {"Noah Kim", "noah.kim@example.com"},
            {"Maya Johnson", "maya.johnson@example.com"},
            {"Ethan Nguyen", "ethan.nguyen@example.com"},
            {"Chloe Wright", "chloe.wright@example.com"},
            {"Lucas Silva", "lucas.silva@example.com"},
            {"Aria Zhang", "aria.zhang@example.com"},
            {"Mateo Lopez", "mateo.lopez@example.com"},
            {"Zoe Thompson", "zoe.thompson@example.com"},
            {"Caleb Park", "caleb.park@example.com"},
            {"Hannah Davis", "hannah.davis@example.com"}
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
            {1, 1}, {2, 2}, {3, 3}, {4, 4}, {5, 5},
            {6, 6}, {7, 7}, {8, 8}, {9, 9}, {10, 10},
            {11, 11}, {12, 12}, {13, 13}, {14, 14}, {15, 15}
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
            {1, 1, 1, 1, Time.valueOf("09:15:00"), Date.valueOf("2026-11-01")},
            {2, 2, 2, 1, Time.valueOf("10:30:00"), Date.valueOf("2026-11-02")},
            {3, 3, 3, 3, Time.valueOf("11:45:00"), Date.valueOf("2026-11-03")},
            {4, 4, 4, 4, Time.valueOf("12:10:00"), Date.valueOf("2026-11-04")},
            {5, 5, 5, 2, Time.valueOf("13:20:00"), Date.valueOf("2026-11-05")},
            {6, 6, 6, 6, Time.valueOf("14:05:00"), Date.valueOf("2026-11-06")},
            {7, 7, 7, 7, Time.valueOf("15:40:00"), Date.valueOf("2026-11-07")},
            {8, 8, 8, 5, Time.valueOf("16:25:00"), Date.valueOf("2026-11-08")},
            {9, 9, 9, 9, Time.valueOf("09:50:00"), Date.valueOf("2026-11-09")},
            {10, 10, 10, 10, Time.valueOf("11:15:00"), Date.valueOf("2026-11-10")},
            {11, 11, 11, 12, Time.valueOf("12:45:00"), Date.valueOf("2026-11-11")},
            {12, 12, 12, 12, Time.valueOf("14:30:00"), Date.valueOf("2026-11-12")},
            {13, 13, 13, 13, Time.valueOf("15:55:00"), Date.valueOf("2026-11-13")},
            {14, 14, 14, 15, Time.valueOf("16:10:00"), Date.valueOf("2026-11-14")},
            {15, 15, 15, 15, Time.valueOf("17:00:00"), Date.valueOf("2026-11-15")}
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
            {1, "Overdue", new BigDecimal("4.50"), true, Date.valueOf("2026-11-16")},
            {2, "Book Damage", new BigDecimal("12.00"), false, Date.valueOf("1970-01-01")},
            {3, "Overdue", new BigDecimal("2.00"), true, Date.valueOf("2026-11-18")},
            {4, "Overdue", new BigDecimal("3.50"), true, Date.valueOf("2026-11-19")},
            {5, "Lost Book", new BigDecimal("35.00"), false, Date.valueOf("1970-01-01")},
            {6, "Overdue", new BigDecimal("1.50"), true, Date.valueOf("2026-11-20")},
            {7, "Book Damage", new BigDecimal("8.00"), true, Date.valueOf("2026-11-21")},
            {8, "Overdue", new BigDecimal("5.00"), false, Date.valueOf("1970-01-01")},
            {9, "Overdue", new BigDecimal("2.50"), true, Date.valueOf("2026-11-22")},
            {10, "Late Return", new BigDecimal("3.00"), true, Date.valueOf("2026-11-23")},
            {11, "Book Damage", new BigDecimal("15.00"), false, Date.valueOf("1970-01-01")},
            {12, "Overdue", new BigDecimal("6.00"), true, Date.valueOf("2026-11-24")},
            {13, "Overdue", new BigDecimal("1.00"), true, Date.valueOf("2026-11-25")},
            {14, "Late Return", new BigDecimal("4.00"), false, Date.valueOf("1970-01-01")},
            {15, "Overdue", new BigDecimal("2.25"), true, Date.valueOf("2026-11-26")}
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
