-- Multi-Branch Library Database Schema (10 tables in BCNF, all columns NOT NULL)

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS FinePayments;
DROP TABLE IF EXISTS Fines;
DROP TABLE IF EXISTS Returns;
DROP TABLE IF EXISTS BorrowRecords;
DROP TABLE IF EXISTS BookCopy;
DROP TABLE IF EXISTS BookAuthor;
DROP TABLE IF EXISTS Authors;
DROP TABLE IF EXISTS Books;
DROP TABLE IF EXISTS Members;
DROP TABLE IF EXISTS Branch;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE Branch (
    BranchID INT AUTO_INCREMENT PRIMARY KEY,
    Name     VARCHAR(100) NOT NULL UNIQUE,
    Address  VARCHAR(200) NOT NULL,
    Phone    VARCHAR(20)  NOT NULL
);

CREATE TABLE Authors (
    AuthorID  INT AUTO_INCREMENT PRIMARY KEY,
    FirstName VARCHAR(50)  NOT NULL,
    LastName  VARCHAR(50)  NOT NULL,
    Bio       VARCHAR(500) NOT NULL
);

CREATE TABLE Books (
    BookID INT AUTO_INCREMENT PRIMARY KEY,
    Title  VARCHAR(150) NOT NULL,
    Genre  VARCHAR(50)  NOT NULL,
    ISBN   VARCHAR(20)  NOT NULL UNIQUE
);

CREATE TABLE BookAuthor (
    AuthorID INT NOT NULL,
    BookID   INT NOT NULL,
    PRIMARY KEY (AuthorID, BookID),
    FOREIGN KEY (AuthorID) REFERENCES Authors(AuthorID) ON DELETE CASCADE,
    FOREIGN KEY (BookID)   REFERENCES Books(BookID)     ON DELETE CASCADE
);

CREATE TABLE Members (
    MemberID INT AUTO_INCREMENT PRIMARY KEY,
    Name     VARCHAR(100) NOT NULL,
    Contact  VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE BookCopy (
    CopyID   INT AUTO_INCREMENT PRIMARY KEY,
    BookID   INT NOT NULL,
    BranchID INT NOT NULL,
    FOREIGN KEY (BookID)   REFERENCES Books(BookID)    ON DELETE CASCADE,
    FOREIGN KEY (BranchID) REFERENCES Branch(BranchID) ON DELETE CASCADE
);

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
);

CREATE TABLE Returns (
    RecordID       INT  PRIMARY KEY,
    ReturnBranchID INT  NOT NULL,
    ReturnDate     DATE NOT NULL,
    FOREIGN KEY (RecordID)       REFERENCES BorrowRecords(RecordID) ON DELETE CASCADE,
    FOREIGN KEY (ReturnBranchID) REFERENCES Branch(BranchID)        ON DELETE CASCADE
);

CREATE TABLE Fines (
    FineID    INT AUTO_INCREMENT PRIMARY KEY,
    RecordID  INT           NOT NULL,
    FineType  ENUM('Overdue','Damage','Lost') NOT NULL,
    Amount    DECIMAL(8, 2) NOT NULL,
    IssueDate DATE          NOT NULL,
    FOREIGN KEY (RecordID) REFERENCES BorrowRecords(RecordID) ON DELETE CASCADE,
    CHECK (Amount > 0)
);

CREATE TABLE FinePayments (
    FineID        INT  PRIMARY KEY,
    PaymentDate   DATE NOT NULL,
    PaymentMethod ENUM('Cash','Card') NOT NULL,
    FOREIGN KEY (FineID) REFERENCES Fines(FineID) ON DELETE CASCADE
);
