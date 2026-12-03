Library Database For MutiBranch Library
○ Team Members
- Michael Chen 017130373
- Tiernan Johnson 017593745
- Nathaniel Ching 017144036
Introduction:
○ Brief Project Overview: We aim to create a library management system that
allows for easy tracking of book borrowing and returning, book inventory, member
account, and fine management.
○ Purpose: This system will maintain an inventory of books across multiple
physical locations, and track overdue books and the fees associated with it.
Objectives:
○ Primary Goals: Build a database to store, query, and manage information about
books, members, borrow records, and fines for a library that has multiple
branches.
○ Functionality Overview:
i. Allow library staff to check out books, verify members, and search for
book availability.
ii. Allow staff to query and locate books across multiple branches.
iii. Calculate and log fines for overdue books.
Proposed Database Schema:
○ Entities: Authors, BookAuthor, Books, Members, BorrowRecords, Branch, Fines, BookCopy
○ Attributes:
i. Authors: AuthorID, FirstName, LastName, Bio
ii. BookAuthor: AuthorID, BookID
iii. Books: BookID, Title, Genre, ISBN
iv. Members: MemberID, Name, Contact
v. BorrowRecords: RecordID, MemberID, CopyID, CheckoutBranchID, ReturnBranchID, BorrowTime, CheckoutDate
vi. Branch: BranchID, Address, Name, Phone
vii. Fines: FineID, RecordID, FineType, Amount, PaidStatus, PaymentDate
viii. BookCopy: CopyID, BookID, BranchID
○ Relationships:
i. A one-to-many relationship between Members and BorrowRecords
ii. A one-to-one relationship between Branch and BookCopy
iii. A one-to-many relationship between Books and BookCopy
iv. A one-to-many relationship between BookCopy and BorrowRecords
v. A one-to-many relationship between BorrowRecords and Fines (A BorrowRecord can have multiple fines e.g. overdue, book damage)
vi. A one-to-many relationship between Books and BookAuthor
vii. A one-to-many relationship between Authors and BookAuthor
Functional Requirements:
○ User Description: Library staff will use the system to do day to day operations
like check books in and out, manage members, handle fines, and locate physical
location of books.
○ Key Functionalities: Display all books, add, update, search members, update
borrow records, and delete obsolete records, find branches that have a copy of a
book, calculate fines.
Tools and Technologies:
○ Database and Technology Stack: Database: MySQL, Libraries: JDBC
○ Development Environment: Eclipse/VScode/IntelliJ.
Conclusion:
○ Expected Outcomes: A library management system with all the stated features
implemented that increases employee productivity.



Project Goal:

The goal of this project is to design and implement a three-tier application that connects to a relational database and performs basic database operations.

Your application may be either:

    a web application, or
    a desktop application

You must use a programming interface that allows your application to communicate with the database.


Required Database API / Library:

Your project must use a database access API appropriate for your programming language.
If you use Java, you must use JDBC (Java Database Connectivity).
If you use Python, you must use a Python database connector API that directly connects Python to your relational database.
If you use another programming language, you must use that language’s standard database connectivity API / driver to connect to the database and execute SQL commands.

Do not use a full ORM (Object-Relational Mapping) such as SQLAlchemy ORM.

The expectation is that you write and execute SQL statements yourself, similar to JDBC usage in Java.

No matter which programming language you choose, your code must:

    connect to the database through a database API/driver,
    execute SQL statements directly,
    support create, read, update, and delete operations

Three-Tier Architecture Requirement:

Your project must follow a three-tier architecture.
1. Presentation Layer

This is the part the user interacts with.

Examples:

    For a web application: JSP pages, Servlets, HTML, CSS, JavaScript
    For a desktop application: graphical user interface forms/screens

2. Application Layer

This layer contains the program logic.

Examples:

    Java: JDBC-based DAO classes, service classes, controllers
    Python: classes or functions that contain business logic and database operations

3. Data Layer

This is the relational database itself.

Examples:

    MySQL
    PostgreSQL
    SQLite
    etc.

Project Requirements
1. Database Design
ER Diagram

Include an ER diagram that clearly shows:

    entities
    attributes
    relationships

Schema Definition

Define the database schema clearly for all tables.
Normalization

All relations must be normalized to BCNF.
You do not need to show the normalization steps.
2. Database Implementation

You must:

    create at least 4 tables (groups of three must create at least 6 tables)
    insert at least 15 rows in each table
    make sure no fields/columns are NULL
    define proper relationships using keys and constraints

3. Required SQL Operations

Your application must support the following SQL operations:

    SELECT: display existing information
    INSERT: add new information
    UPDATE: edit existing information
    DELETE: remove existing information

These operations must be executed from your application through the required database API/driver.
Functional Requirements

Your report should explain:

    who the users are
    how users access the system
    what features the system provides
    the process for each feature
    the inputs and outputs of each function

Examples of features:

searching for records, adding new records, updating records, deleting records, viewing details.
Non-Functional Requirements (Optional)

You may also include non-functional requirements such as:

        performance
        security
        scalability
        accessibility
        maintainability
