package app;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Handles resetting, creating, and seeding the Multi-Branch Library database.
 *
 * Schema notes (all relations in BCNF, every column NOT NULL):
 *  - A borrow record with no row in Returns means the copy is still checked out.
 *  - A fine with no row in FinePayments means the fine is unpaid.
 *  This removes the need for nullable ReturnBranchID / PaymentDate columns.
 *
 * Run this class directly to wipe and re-seed the database.
 */
public class DatabaseSetup {

    public static void main(String[] args) {
        try (Connection conn = DBConnection.getConnection()) {
            resetAndSeed(conn);
            System.out.println("Database reset and seeded successfully.");
        } catch (SQLException e) {
            System.err.println("Database setup failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** Drops existing tables, recreates the schema, and inserts example data. */
    public static void resetAndSeed(Connection conn) throws SQLException {
        dropTables(conn);
        createTables(conn);
        insertExampleData(conn);
    }

    /** Drops tables in reverse foreign-key order so the schema starts fresh. */
    public static void dropTables(Connection conn) throws SQLException {
        String[] tables = {
                "FinePayments", "Fines", "Returns", "BorrowRecords", "BookCopy",
                "BookAuthor", "Authors", "Books", "Members", "Branch"
        };
        try (Statement stmt = conn.createStatement()) {
            // Disabled while dropping so leftover tables from older versions can't block us
            stmt.execute("SET FOREIGN_KEY_CHECKS = 0");
            for (String table : tables) {
                stmt.executeUpdate("DROP TABLE IF EXISTS " + table);
            }
            stmt.execute("SET FOREIGN_KEY_CHECKS = 1");
        }
    }

    /** Creates all library tables with NOT NULL constraints and foreign keys. */
    public static void createTables(Connection conn) throws SQLException {
        String[] ddlStatements = {
                """
            CREATE TABLE Branch (
                BranchID INT AUTO_INCREMENT PRIMARY KEY,
                Name     VARCHAR(100) NOT NULL UNIQUE,
                Address  VARCHAR(200) NOT NULL,
                Phone    VARCHAR(20)  NOT NULL
            )
            """,
                """
            CREATE TABLE Authors (
                AuthorID  INT AUTO_INCREMENT PRIMARY KEY,
                FirstName VARCHAR(50)  NOT NULL,
                LastName  VARCHAR(50)  NOT NULL,
                Bio       VARCHAR(500) NOT NULL
            )
            """,
                """
            CREATE TABLE Books (
                BookID INT AUTO_INCREMENT PRIMARY KEY,
                Title  VARCHAR(150) NOT NULL,
                Genre  VARCHAR(50)  NOT NULL,
                ISBN   VARCHAR(20)  NOT NULL UNIQUE
            )
            """,
                """
            CREATE TABLE BookAuthor (
                AuthorID INT NOT NULL,
                BookID   INT NOT NULL,
                PRIMARY KEY (AuthorID, BookID),
                FOREIGN KEY (AuthorID) REFERENCES Authors(AuthorID) ON DELETE CASCADE,
                FOREIGN KEY (BookID)   REFERENCES Books(BookID)     ON DELETE CASCADE
            )
            """,
                """
            CREATE TABLE Members (
                MemberID INT AUTO_INCREMENT PRIMARY KEY,
                Name     VARCHAR(100) NOT NULL,
                Contact  VARCHAR(100) NOT NULL UNIQUE
            )
            """,
                """
            CREATE TABLE BookCopy (
                CopyID   INT AUTO_INCREMENT PRIMARY KEY,
                BookID   INT NOT NULL,
                BranchID INT NOT NULL,
                FOREIGN KEY (BookID)   REFERENCES Books(BookID)    ON DELETE CASCADE,
                FOREIGN KEY (BranchID) REFERENCES Branch(BranchID) ON DELETE CASCADE
            )
            """,
                """
            CREATE TABLE BorrowRecords (
                RecordID         INT AUTO_INCREMENT PRIMARY KEY,
                MemberID         INT  NOT NULL,
                CopyID           INT  NOT NULL,
                CheckoutBranchID INT  NOT NULL,
                CheckoutDate     DATE NOT NULL,
                DueDate          DATE NOT NULL,
                FOREIGN KEY (MemberID)         REFERENCES Members(MemberID) ON DELETE CASCADE,
                FOREIGN KEY (CopyID)           REFERENCES BookCopy(CopyID)  ON DELETE CASCADE,
                FOREIGN KEY (CheckoutBranchID) REFERENCES Branch(BranchID)  ON DELETE CASCADE,
                CHECK (DueDate >= CheckoutDate)
            )
            """,
                """
            CREATE TABLE Returns (
                RecordID       INT  PRIMARY KEY,
                ReturnBranchID INT  NOT NULL,
                ReturnDate     DATE NOT NULL,
                FOREIGN KEY (RecordID)       REFERENCES BorrowRecords(RecordID) ON DELETE CASCADE,
                FOREIGN KEY (ReturnBranchID) REFERENCES Branch(BranchID)        ON DELETE CASCADE
            )
            """,
                """
            CREATE TABLE Fines (
                FineID    INT AUTO_INCREMENT PRIMARY KEY,
                RecordID  INT           NOT NULL,
                FineType  ENUM('Overdue','Damage','Lost') NOT NULL,
                Amount    DECIMAL(8, 2) NOT NULL,
                IssueDate DATE          NOT NULL,
                FOREIGN KEY (RecordID) REFERENCES BorrowRecords(RecordID) ON DELETE CASCADE,
                CHECK (Amount > 0)
            )
            """,
                """
            CREATE TABLE FinePayments (
                FineID        INT  PRIMARY KEY,
                PaymentDate   DATE NOT NULL,
                PaymentMethod ENUM('Cash','Card') NOT NULL,
                FOREIGN KEY (FineID) REFERENCES Fines(FineID) ON DELETE CASCADE
            )
            """
        };
        try (Statement stmt = conn.createStatement()) {
            for (String ddl : ddlStatements) {
                stmt.executeUpdate(ddl);
            }
        }
    }

    /** Inserts starter example rows into all tables (15+ rows each). */
    public static void insertExampleData(Connection conn) throws SQLException {
        insertBranches(conn);
        insertAuthors(conn);
        insertBooks(conn);
        insertBookAuthors(conn);
        insertMembers(conn);
        insertBookCopies(conn);
        insertBorrowRecords(conn);
        insertReturns(conn);
        insertFines(conn);
        insertFinePayments(conn);
    }

    
    // Generic batch helper: each row's values are bound in column order
    private static void batchInsert(Connection conn, String sql, Object[][] rows) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] row : rows) {
                for (int i = 0; i < row.length; i++) {
                    ps.setObject(i + 1, row[i]);
                }
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertBranches(Connection conn) throws SQLException {
        batchInsert(conn, "INSERT INTO Branch (Name, Address, Phone) VALUES (?, ?, ?)", new Object[][] {
                {"Central Library",      "100 Main St, San Jose, CA",            "408-555-0101"},
                {"Eastside Branch",      "250 Alum Rock Ave, San Jose, CA",      "408-555-0102"},
                {"Westgate Branch",      "1600 Saratoga Ave, San Jose, CA",      "408-555-0103"},
                {"Willow Glen Branch",   "1157 Minnesota Ave, San Jose, CA",     "408-555-0104"},
                {"Almaden Branch",       "6445 Camden Ave, San Jose, CA",        "408-555-0105"},
                {"Berryessa Branch",     "3355 Noble Ave, San Jose, CA",         "408-555-0106"},
                {"Cambrian Branch",      "1780 Hillsdale Ave, San Jose, CA",     "408-555-0107"},
                {"Evergreen Branch",     "2635 Aborn Rd, San Jose, CA",          "408-555-0108"},
                {"Rose Garden Branch",   "1580 Naglee Ave, San Jose, CA",        "408-555-0109"},
                {"Santa Teresa Branch",  "290 International Cir, San Jose, CA",  "408-555-0110"},
                {"Tully Branch",         "880 Tully Rd, San Jose, CA",           "408-555-0111"},
                {"Alviso Branch",        "5050 N First St, San Jose, CA",        "408-555-0112"},
                {"Bascom Branch",        "1000 S Bascom Ave, San Jose, CA",      "408-555-0113"},
                {"Pearl Avenue Branch",  "4270 Pearl Ave, San Jose, CA",         "408-555-0114"},
                {"Seven Trees Branch",   "3590 Cas Dr, San Jose, CA",            "408-555-0115"}
        });
    }

    private static void insertAuthors(Connection conn) throws SQLException {
        batchInsert(conn, "INSERT INTO Authors (FirstName, LastName, Bio) VALUES (?, ?, ?)", new Object[][] {
                {"Abraham",   "Silberschatz", "Professor of Computer Science and database systems author."},
                {"Robert",    "Martin",       "Software engineer and author focused on clean code practices."},
                {"Martin",    "Kleppmann",    "Researcher and author of distributed systems literature."},
                {"Andrew",    "Hunt",         "Programmer and co-founder of the Pragmatic Bookshelf."},
                {"David",     "Thomas",       "Programmer and co-author of The Pragmatic Programmer."},
                {"Joshua",    "Bloch",        "Software engineer who led the design of the Java Collections Framework."},
                {"Thomas",    "Cormen",       "Computer science professor and algorithms textbook author."},
                {"Martin",    "Fowler",       "Software developer and author on refactoring and design."},
                {"Eric",      "Freeman",      "Computer scientist and author of the Head First series."},
                {"Steve",     "McConnell",    "Author on software construction and project estimation."},
                {"Frederick", "Brooks",       "Computer architect and author on software project management."},
                {"Harold",    "Abelson",      "MIT professor and co-author of SICP."},
                {"James",     "Kurose",       "Professor and author on computer networking."},
                {"Frank",     "Herbert",      "Science fiction author best known for Dune."},
                {"Harper",    "Lee",          "American novelist, author of To Kill a Mockingbird."},
                {"George",    "Orwell",       "English novelist and essayist, author of 1984."},
                {"Gerald",    "Sussman",      "MIT professor and co-author of SICP."},
                {"Keith",     "Ross",         "Professor and co-author of a top-down networking textbook."}
        });
    }

    private static void insertBooks(Connection conn) throws SQLException {
        batchInsert(conn, "INSERT INTO Books (Title, Genre, ISBN) VALUES (?, ?, ?)", new Object[][] {
                {"Database System Concepts",                         "Computer Science",     "978-0078022159"},
                {"Clean Code",                                       "Software Engineering", "978-0132350884"},
                {"Designing Data-Intensive Applications",            "Databases",            "978-1449373320"},
                {"The Pragmatic Programmer",                         "Software Engineering", "978-0135957059"},
                {"Effective Java",                                   "Programming",          "978-0134685991"},
                {"Introduction to Algorithms",                       "Computer Science",     "978-0262046305"},
                {"Refactoring",                                      "Software Engineering", "978-0134757599"},
                {"Head First Design Patterns",                       "Programming",          "978-1492078005"},
                {"Code Complete",                                    "Software Engineering", "978-0735619678"},
                {"The Mythical Man-Month",                           "Software Engineering", "978-0201835953"},
                {"Structure and Interpretation of Computer Programs","Computer Science",     "978-0262510875"},
                {"Computer Networking: A Top-Down Approach",         "Networking",           "978-0133594140"},
                {"Dune",                                             "Science Fiction",      "978-0441172719"},
                {"To Kill a Mockingbird",                            "Fiction",              "978-0060935467"},
                {"1984",                                             "Fiction",              "978-0451524935"}
        });
    }

    private static void insertBookAuthors(Connection conn) throws SQLException {
        batchInsert(conn, "INSERT INTO BookAuthor (AuthorID, BookID) VALUES (?, ?)", new Object[][] {
                {1, 1}, {2, 2}, {3, 3}, {4, 4}, {5, 4}, {6, 5}, {7, 6}, {8, 7}, {9, 8},
                {10, 9}, {11, 10}, {12, 11}, {17, 11}, {13, 12}, {18, 12}, {14, 13}, {15, 14}, {16, 15}
        });
    }

    private static void insertMembers(Connection conn) throws SQLException {
        batchInsert(conn, "INSERT INTO Members (Name, Contact) VALUES (?, ?)", new Object[][] {
                {"Alice Rivera",    "alice.rivera@example.com"},
                {"Marcus Chen",     "marcus.chen@example.com"},
                {"Priya Patel",     "priya.patel@example.com"},
                {"Daniel Kim",      "daniel.kim@example.com"},
                {"Sofia Martinez",  "sofia.martinez@example.com"},
                {"James Nguyen",    "james.nguyen@example.com"},
                {"Emily Johnson",   "emily.johnson@example.com"},
                {"Omar Haddad",     "omar.haddad@example.com"},
                {"Grace Lee",       "grace.lee@example.com"},
                {"Lucas Silva",     "lucas.silva@example.com"},
                {"Hannah Brooks",   "hannah.brooks@example.com"},
                {"Arjun Mehta",     "arjun.mehta@example.com"},
                {"Chloe Dubois",    "chloe.dubois@example.com"},
                {"Ethan Walker",    "ethan.walker@example.com"},
                {"Mia Tanaka",      "mia.tanaka@example.com"}
        });
    }

    private static void insertBookCopies(Connection conn) throws SQLException {
        // BranchID is where the copy currently sits (copies move to the branch they are returned to)
        batchInsert(conn, "INSERT INTO BookCopy (BookID, BranchID) VALUES (?, ?)", new Object[][] {
                {1, 1}, {1, 2}, {1, 4}, {2, 1}, {2, 3}, {3, 2}, {3, 5}, {4, 6}, {5, 1}, {5, 1},
                {6, 8}, {6, 3}, {7, 9}, {8, 10}, {9, 11}, {10, 3}, {11, 13}, {12, 14}, {13, 15},
                {13, 1}, {14, 2}, {14, 6}, {15, 3}, {15, 9}, {15, 12}
        });
    }

    private static void insertBorrowRecords(Connection conn) throws SQLException {
        // Loan period is 14 days. Records 19-24 have no Returns row, so they are still checked out.
        batchInsert(conn, "INSERT INTO BorrowRecords (MemberID, CopyID, CheckoutBranchID, CheckoutDate, DueDate) "
                + "VALUES (?, ?, ?, ?, ?)", new Object[][] {
                {1, 1, 1, Date.valueOf("2026-09-01"), Date.valueOf("2026-09-15")},
                {2, 4, 1, Date.valueOf("2026-09-03"), Date.valueOf("2026-09-17")},
                {3, 6, 2, Date.valueOf("2026-09-05"), Date.valueOf("2026-09-19")},
                {4, 8, 6, Date.valueOf("2026-09-08"), Date.valueOf("2026-09-22")},
                {5, 9, 7, Date.valueOf("2026-09-10"), Date.valueOf("2026-09-24")},
                {6, 11, 8, Date.valueOf("2026-09-12"), Date.valueOf("2026-09-26")},
                {7, 13, 9, Date.valueOf("2026-09-15"), Date.valueOf("2026-09-29")},
                {8, 14, 10, Date.valueOf("2026-09-18"), Date.valueOf("2026-10-02")},
                {9, 16, 12, Date.valueOf("2026-09-20"), Date.valueOf("2026-10-04")},
                {10, 18, 14, Date.valueOf("2026-09-25"), Date.valueOf("2026-10-09")},
                {11, 19, 15, Date.valueOf("2026-10-01"), Date.valueOf("2026-10-15")},
                {12, 21, 2, Date.valueOf("2026-10-03"), Date.valueOf("2026-10-17")},
                {13, 23, 3, Date.valueOf("2026-10-06"), Date.valueOf("2026-10-20")},
                {14, 2, 2, Date.valueOf("2026-10-10"), Date.valueOf("2026-10-24")},
                {15, 5, 3, Date.valueOf("2026-10-14"), Date.valueOf("2026-10-28")},
                {1, 7, 5, Date.valueOf("2026-10-20"), Date.valueOf("2026-11-03")},
                {2, 10, 1, Date.valueOf("2026-10-25"), Date.valueOf("2026-11-08")},
                {3, 12, 3, Date.valueOf("2026-11-01"), Date.valueOf("2026-11-15")},
                {4, 15, 11, Date.valueOf("2026-11-05"), Date.valueOf("2026-11-19")},
                {5, 17, 13, Date.valueOf("2026-11-10"), Date.valueOf("2026-11-24")},
                {6, 20, 1, Date.valueOf("2026-11-25"), Date.valueOf("2026-12-09")},
                {7, 22, 6, Date.valueOf("2026-11-28"), Date.valueOf("2026-12-12")},
                {8, 24, 9, Date.valueOf("2026-12-01"), Date.valueOf("2026-12-15")},
                {9, 3, 4, Date.valueOf("2026-10-15"), Date.valueOf("2026-10-29")}
        });
    }

    private static void insertReturns(Connection conn) throws SQLException {
        batchInsert(conn, "INSERT INTO Returns (RecordID, ReturnBranchID, ReturnDate) VALUES (?, ?, ?)", new Object[][] {
                {1, 1, Date.valueOf("2026-09-11")},
                {2, 1, Date.valueOf("2026-09-23")},
                {3, 2, Date.valueOf("2026-09-19")},
                {4, 6, Date.valueOf("2026-10-03")},
                {5, 1, Date.valueOf("2026-09-28")},
                {6, 8, Date.valueOf("2026-09-28")},
                {7, 9, Date.valueOf("2026-10-15")},
                {8, 10, Date.valueOf("2026-10-09")},
                {9, 3, Date.valueOf("2026-10-07")},
                {10, 14, Date.valueOf("2026-10-19")},
                {11, 15, Date.valueOf("2026-10-16")},
                {12, 2, Date.valueOf("2026-10-22")},
                {13, 3, Date.valueOf("2026-11-03")},
                {14, 2, Date.valueOf("2026-11-01")},
                {15, 3, Date.valueOf("2026-10-26")},
                {16, 5, Date.valueOf("2026-11-09")},
                {17, 1, Date.valueOf("2026-11-07")},
                {18, 3, Date.valueOf("2026-11-27")}
        });
    }

    private static void insertFines(Connection conn) throws SQLException {
        // Overdue fines = $0.25 per day late, issued on the return date
        batchInsert(conn, "INSERT INTO Fines (RecordID, FineType, Amount, IssueDate) VALUES (?, ?, ?, ?)", new Object[][] {
                {3, "Damage", new BigDecimal("12.00"), Date.valueOf("2026-09-19")},
                {2, "Overdue", new BigDecimal("1.50"), Date.valueOf("2026-09-23")},
                {5, "Overdue", new BigDecimal("1.00"), Date.valueOf("2026-09-28")},
                {6, "Overdue", new BigDecimal("0.50"), Date.valueOf("2026-09-28")},
                {4, "Overdue", new BigDecimal("2.75"), Date.valueOf("2026-10-03")},
                {9, "Overdue", new BigDecimal("0.75"), Date.valueOf("2026-10-07")},
                {8, "Overdue", new BigDecimal("1.75"), Date.valueOf("2026-10-09")},
                {7, "Overdue", new BigDecimal("4.00"), Date.valueOf("2026-10-15")},
                {11, "Overdue", new BigDecimal("0.25"), Date.valueOf("2026-10-16")},
                {10, "Overdue", new BigDecimal("2.50"), Date.valueOf("2026-10-19")},
                {12, "Overdue", new BigDecimal("1.25"), Date.valueOf("2026-10-22")},
                {15, "Damage", new BigDecimal("8.50"), Date.valueOf("2026-10-26")},
                {14, "Overdue", new BigDecimal("2.00"), Date.valueOf("2026-11-01")},
                {13, "Overdue", new BigDecimal("3.50"), Date.valueOf("2026-11-03")},
                {16, "Overdue", new BigDecimal("1.50"), Date.valueOf("2026-11-09")},
                {24, "Lost", new BigDecimal("45.00"), Date.valueOf("2026-11-20")},
                {18, "Overdue", new BigDecimal("3.00"), Date.valueOf("2026-11-27")}
        });
    }

    private static void insertFinePayments(Connection conn) throws SQLException {
        // Fines 16 and 17 have no payment row, so they show as unpaid
        batchInsert(conn, "INSERT INTO FinePayments (FineID, PaymentDate, PaymentMethod) VALUES (?, ?, ?)", new Object[][] {
                {1, Date.valueOf("2026-09-22"), "Card"},
                {2, Date.valueOf("2026-09-26"), "Cash"},
                {3, Date.valueOf("2026-10-01"), "Card"},
                {4, Date.valueOf("2026-10-01"), "Cash"},
                {5, Date.valueOf("2026-10-06"), "Card"},
                {6, Date.valueOf("2026-10-10"), "Cash"},
                {7, Date.valueOf("2026-10-12"), "Card"},
                {8, Date.valueOf("2026-10-18"), "Cash"},
                {9, Date.valueOf("2026-10-19"), "Card"},
                {10, Date.valueOf("2026-10-22"), "Cash"},
                {11, Date.valueOf("2026-10-25"), "Card"},
                {12, Date.valueOf("2026-10-29"), "Cash"},
                {13, Date.valueOf("2026-11-04"), "Card"},
                {14, Date.valueOf("2026-11-06"), "Cash"},
                {15, Date.valueOf("2026-11-12"), "Card"}
        });
    }
}
