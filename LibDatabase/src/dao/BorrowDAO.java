package dao;

import db.DBConnection;
import model.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class BorrowDAO {

    public static final int LOAN_DAYS = 14;
    public static final BigDecimal FINE_PER_DAY = new BigDecimal("0.25");

    // Shared SELECT: each borrow record with names filled in, plus its return if there is one.
    // LEFT JOIN keeps records that have no Returns row (still checked out); their return columns come back NULL.
    private static final String SELECT_RECORDS =
            "SELECT rec.RecordID, rec.MemberID, m.Name AS MemberName, rec.CopyID, b.Title, "
                    + "       cb.Name AS CheckoutBranch, rec.CheckoutDate, rec.DueDate, "
                    + "       rb.Name AS ReturnBranch, r.ReturnDate "
                    + "FROM BorrowRecords rec "
                    + "JOIN Members m   ON m.MemberID = rec.MemberID "
                    + "JOIN BookCopy c  ON c.CopyID = rec.CopyID "
                    + "JOIN Books b     ON b.BookID = c.BookID "
                    + "JOIN Branch cb   ON cb.BranchID = rec.CheckoutBranchID "
                    + "LEFT JOIN Returns r ON r.RecordID = rec.RecordID "
                    + "LEFT JOIN Branch rb ON rb.BranchID = r.ReturnBranchID ";

    private BorrowRecord mapRow(ResultSet rs) throws SQLException {
        Date returned = rs.getDate("ReturnDate");   // null when there is no Returns row
        return new BorrowRecord(
                rs.getInt("RecordID"), rs.getInt("MemberID"), rs.getString("MemberName"),
                rs.getInt("CopyID"), rs.getString("Title"), rs.getString("CheckoutBranch"),
                rs.getDate("CheckoutDate").toLocalDate(), rs.getDate("DueDate").toLocalDate(),
                rs.getString("ReturnBranch"), returned == null ? null : returned.toLocalDate());
    }

    // Runs a SELECT_RECORDS query with optional extra SQL and one optional parameter
    private List<BorrowRecord> query(String extraSql, Object param) throws SQLException {
        List<BorrowRecord> records = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_RECORDS + extraSql)) {
            if (param != null) ps.setObject(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    records.add(mapRow(rs));
                }
            }
        }
        return records;
    }

    //READ
    public List<BorrowRecord> getAllRecords() throws SQLException {
        return query("ORDER BY rec.CheckoutDate DESC", null);
    }

    /** Copies that are out right now (no Returns row). */
    public List<BorrowRecord> getCheckedOut() throws SQLException {
        return query("WHERE r.RecordID IS NULL ORDER BY rec.DueDate", null);
    }

    /** Copies that are out AND past their due date. */
    public List<BorrowRecord> getOverdue() throws SQLException {
        return query("WHERE r.RecordID IS NULL AND rec.DueDate < ? ORDER BY rec.DueDate", Date.valueOf(LocalDate.now()));
    }

    public List<BorrowRecord> getRecordsByMember(int memberId) throws SQLException {
        return query("WHERE rec.MemberID = ? ORDER BY rec.CheckoutDate DESC", memberId);
    }

    /** Returns null if not found. */
    public BorrowRecord getRecordById(int recordId) throws SQLException {
        List<BorrowRecord> list = query("WHERE rec.RecordID = ?", recordId);
        return list.isEmpty() ? null : list.get(0);
    }

    //CREATE
    /** Checks out a copy today. Returns the new RecordID. */
    public int checkoutBook(int memberId, int copyId) throws SQLException {
        return checkoutBook(memberId, copyId, LocalDate.now());
    }

    /** Checks out a copy on a given date (useful for testing overdue fines). */
    public int checkoutBook(int memberId, int copyId, LocalDate checkoutDate) throws SQLException {
        BookCopy copy = new BookCopyDAO().getCopyById(copyId);
        if (copy == null) {
            throw new IllegalArgumentException("Copy " + copyId + " does not exist.");
        }
        if (!copy.isAvailable()) {
            throw new IllegalStateException("Copy " + copyId + " is already checked out.");
        }

        String sql = "INSERT INTO BorrowRecords (MemberID, CopyID, CheckoutBranchID, CheckoutDate, DueDate) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, memberId);
            ps.setInt(2, copyId);
            ps.setInt(3, copy.getBranchId());
            ps.setDate(4, Date.valueOf(checkoutDate));
            ps.setDate(5, Date.valueOf(checkoutDate.plusDays(LOAN_DAYS)));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    //CREATE - return
    /**
     * Returns a copy today at the given branch. In ONE transaction:
     *  1. adds a Returns row,
     *  2. moves the copy to the branch it was returned to,
     *  3. adds an Overdue fine if it is late.
     * Returns the fine amount (0 if on time).
     */
    public BigDecimal returnBook(int recordId, int returnBranchId) throws SQLException {
        BorrowRecord rec = getRecordById(recordId);
        if (rec == null) {
            throw new IllegalArgumentException("Borrow record " + recordId + " does not exist.");
        }
        if (rec.isReturned()) {
            throw new IllegalStateException("Record " + recordId + " was already returned.");
        }

        LocalDate today = LocalDate.now();
        long daysLate = ChronoUnit.DAYS.between(rec.getDueDate(), today);
        BigDecimal fine = daysLate > 0 ? FINE_PER_DAY.multiply(BigDecimal.valueOf(daysLate)) : BigDecimal.ZERO;

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);   // start transaction: nothing is saved until commit()
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO Returns (RecordID, ReturnBranchID, ReturnDate) VALUES (?, ?, ?)")) {
                    ps.setInt(1, recordId);
                    ps.setInt(2, returnBranchId);
                    ps.setDate(3, Date.valueOf(today));
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE BookCopy SET BranchID = ? WHERE CopyID = ?")) {
                    ps.setInt(1, returnBranchId);
                    ps.setInt(2, rec.getCopyId());
                    ps.executeUpdate();
                }
                if (fine.signum() > 0) {
                    try (PreparedStatement ps = conn.prepareStatement("INSERT INTO Fines (RecordID, FineType, Amount, IssueDate) VALUES (?, 'Overdue', ?, ?)")) {
                        ps.setInt(1, recordId);
                        ps.setBigDecimal(2, fine);
                        ps.setDate(3, Date.valueOf(today));
                        ps.executeUpdate();
                    }
                }
                conn.commit();           // all three steps saved together
            } catch (SQLException e) {
                conn.rollback();         // something failed: undo every step
                throw e;
            }
        }
        return fine;
    }

    //UPDATE -extend due date
    public LocalDate renewLoan(int recordId) throws SQLException {
        BorrowRecord rec = getRecordById(recordId);
        if (rec == null) {
            throw new IllegalArgumentException("Borrow record " + recordId + " does not exist.");
        }
        if (rec.isReturned()) {
            throw new IllegalStateException("Record " + recordId + " was already returned.");
        }
        if (rec.isOverdue()) {
            throw new IllegalStateException("Record " + recordId + " is overdue and must be returned first.");
        }

        LocalDate newDue = rec.getDueDate().plusDays(LOAN_DAYS);
        String sql = "UPDATE BorrowRecords SET DueDate = ? WHERE RecordID = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(newDue));
            ps.setInt(2, recordId);
            ps.executeUpdate();
        }
        return newDue;
    }

    //DELETE - remove obsolete record
    public boolean deleteRecord(int recordId) throws SQLException {
        String sql = "DELETE FROM BorrowRecords WHERE RecordID = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, recordId);
            return ps.executeUpdate() > 0;
        }
    }
}