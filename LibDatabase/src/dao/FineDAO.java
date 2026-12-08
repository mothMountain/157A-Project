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
import java.util.ArrayList;
import java.util.List;

public class FineDAO {

    // Shared SELECT: each fine with the member and book it belongs to, plus its payment if there is one.
    // LEFT JOIN keeps unpaid fines (no FinePayments row); their payment columns come back NULL.
    private static final String SELECT_FINES =
            "SELECT f.FineID, f.RecordID, m.Name AS MemberName, b.Title, f.FineType, f.Amount, f.IssueDate, "
                    + "       p.PaymentDate, p.PaymentMethod "
                    + "FROM Fines f "
                    + "JOIN BorrowRecords rec ON rec.RecordID = f.RecordID "
                    + "JOIN Members m         ON m.MemberID = rec.MemberID "
                    + "JOIN BookCopy c        ON c.CopyID = rec.CopyID "
                    + "JOIN Books b           ON b.BookID = c.BookID "
                    + "LEFT JOIN FinePayments p ON p.FineID = f.FineID ";

    private Fine mapRow(ResultSet rs) throws SQLException {
        Date paid = rs.getDate("PaymentDate");   // null when there is no FinePayments row
        return new Fine(rs.getInt("FineID"), rs.getInt("RecordID"), rs.getString("MemberName"),
                rs.getString("Title"), rs.getString("FineType"), rs.getBigDecimal("Amount"),
                rs.getDate("IssueDate").toLocalDate(),
                paid == null ? null : paid.toLocalDate(), rs.getString("PaymentMethod"));
    }

    private List<Fine> query(String extraSql, Integer param) throws SQLException {
        List<Fine> fines = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_FINES + extraSql)) {
            if (param != null) ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    fines.add(mapRow(rs));
                }
            }
        }
        return fines;
    }

    //READ
    public List<Fine> getAllFines() throws SQLException {
        return query("ORDER BY f.IssueDate DESC", null);
    }

    public List<Fine> getUnpaidFines() throws SQLException {
        return query("WHERE p.FineID IS NULL ORDER BY f.IssueDate DESC", null);
    }

    public List<Fine> getFinesByMember(int memberId) throws SQLException {
        return query("WHERE rec.MemberID = ? ORDER BY f.IssueDate DESC", memberId);
    }

    /** Returns null if not found. */
    public Fine getFineById(int fineId) throws SQLException {
        List<Fine> list = query("WHERE f.FineID = ?", fineId);
        return list.isEmpty() ? null : list.get(0);
    }

    /** Total of a member's fines that have no payment row. */
    public BigDecimal getUnpaidTotal(int memberId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(f.Amount), 0) AS Total "
                + "FROM Fines f "
                + "JOIN BorrowRecords rec ON rec.RecordID = f.RecordID "
                + "LEFT JOIN FinePayments p ON p.FineID = f.FineID "
                + "WHERE rec.MemberID = ? AND p.FineID IS NULL";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal("Total");
            }
        }
    }

    //CREATE
    /** Adds a fine by hand (e.g. Damage or Lost). Returns the new FineID. */
    public int addFine(int recordId, String fineType, BigDecimal amount) throws SQLException {
        checkTypeAndAmount(fineType, amount);
        String sql = "INSERT INTO Fines (RecordID, FineType, Amount, IssueDate) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, recordId);
            ps.setString(2, fineType);
            ps.setBigDecimal(3, amount);
            ps.setDate(4, Date.valueOf(LocalDate.now()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    /** Pays a fine today by adding its FinePayments row. Method must be Cash or Card. */
    public void payFine(int fineId, String method) throws SQLException {
        if (!method.equals("Cash") && !method.equals("Card")) {
            throw new IllegalArgumentException("Payment method must be Cash or Card.");
        }
        Fine fine = getFineById(fineId);
        if (fine == null) {
            throw new IllegalArgumentException("Fine " + fineId + " does not exist.");
        }
        if (fine.isPaid()) {
            throw new IllegalStateException("Fine " + fineId + " was already paid on " + fine.getPaymentDate() + ".");
        }

        String sql = "INSERT INTO FinePayments (FineID, PaymentDate, PaymentMethod) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, fineId);
            ps.setDate(2, Date.valueOf(LocalDate.now()));
            ps.setString(3, method);
            ps.executeUpdate();
        }
    }

    //UPDATE
    /** Changes a fine's type or amount. Paid fines can't be changed. */
    public boolean updateFine(int fineId, String fineType, BigDecimal amount) throws SQLException {
        checkTypeAndAmount(fineType, amount);
        Fine fine = getFineById(fineId);
        if (fine != null && fine.isPaid()) {
            throw new IllegalStateException("Fine " + fineId + " is already paid and can't be changed.");
        }
        String sql = "UPDATE Fines SET FineType = ?, Amount = ? WHERE FineID = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fineType);
            ps.setBigDecimal(2, amount);
            ps.setInt(3, fineId);
            return ps.executeUpdate() > 0;
        }
    }

    //DELETE
    /** Deletes a fine (e.g. waived). Its payment row, if any, is removed too (ON DELETE CASCADE). */
    public boolean deleteFine(int fineId) throws SQLException {
        String sql = "DELETE FROM Fines WHERE FineID = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, fineId);
            return ps.executeUpdate() > 0;
        }
    }

    //helper
    private void checkTypeAndAmount(String fineType, BigDecimal amount) {
        if (!fineType.equals("Overdue") && !fineType.equals("Damage") && !fineType.equals("Lost")) {
            throw new IllegalArgumentException("Fine type must be Overdue, Damage, or Lost.");
        }
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Fine amount must be greater than 0.");
        }
    }
}