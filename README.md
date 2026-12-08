# Multi-Branch Library Management System

## Project Overview

A three-tier Java desktop application (Java Swing + JDBC + MySQL) for managing a multi-branch library system. It tracks books, authors, physical copies across branches, library members, checkouts, cross-branch returns, and overdue/damage fines across a 10-table BCNF relational database (`Branch`, `Authors`, `Books`, `BookAuthor`, `Members`, `BookCopy`, `BorrowRecords`, `Returns`, `Fines`, and `FinePayments`).

## Dependencies & Required Software

- **Java Development Kit (JDK):** JDK 21 or newer
- **MySQL Server:** Running locally on port `3306`
- **MySQL Connector/J (JDBC Driver):** `mysql-connector-j` `.jar` (must be added to your project's classpath / Referenced Libraries)
- **IDE (optional):** VS Code (with *Extension Pack for Java*), IntelliJ IDEA, or Eclipse

## Database Configuration

1. **Start MySQL Server** (for example, on macOS with Homebrew):
   ```bash
   brew services start mysql
   ```
2. **Create the database and user** expected by `DBConnection.java` and `DatabaseSetup.java`:
   ```sql
   CREATE DATABASE IF NOT EXISTS mydb;
   CREATE USER IF NOT EXISTS 'mydbuser'@'localhost' IDENTIFIED BY 'mydbpass';
   GRANT ALL PRIVILEGES ON mydb.* TO 'mydbuser'@'localhost';
   FLUSH PRIVILEGES;
   ```
3. *(Optional)* If you want to initialize the database manually without running the Java app, execute the standalone SQL scripts in order:
   ```bash
   mysql -u mydbuser -pmydbpass mydb < create_schema.sql
   mysql -u mydbuser -pmydbpass mydb < initialize_data.sql
   ```

## Setting Up and Running the Project

1. **Clone the repository:**
   ```bash
   git clone https://github.com/mothMountain/157A-Project.git
   cd 157A-Project
   ```
2. **Add the JDBC driver:**
   - Download `mysql-connector-j-<version>.jar` and add it to your IDE's **Referenced Libraries** / **Project Libraries** (in VS Code, set `"java.project.referencedLibraries"` in `settings.json` to the path of the `.jar`).
3. **Compile and run from the terminal:**
   ```bash
   javac -d LibDatabase/bin LibDatabase/src/module-info.java LibDatabase/src/app/*.java
   java -cp "LibDatabase/bin:/path/to/mysql-connector-j.jar" app.LibDatabase
   ```
   Running `app.LibDatabase` automatically resets and seeds all 10 tables in `mydb` via `DatabaseSetup.resetAndSeed(...)` and launches the `LibGUI` Swing window.
