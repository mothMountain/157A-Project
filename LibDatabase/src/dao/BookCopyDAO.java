package dao;

import db.DBConnection;
import model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookCopyDAO {

    private static final String SELECT_COPIES = "SELECT c.CopyID, c.BookID, b.Title, c.BranchID, br.Name AS BranchName, "
            + "  NOT EXISTS (SELECT 1 FROM BorrowRecords rec "
            + "              LEFT JOIN Returns r ON r.RecordID = rec.RecordID "
            + "              WHERE rec.CopyID = c.CopyID AND r.RecordID IS NULL) AS Available "
            + "FROM BookCopy c "
            + "JOIN Books b   ON b.BookID = c.BookID "
            + "JOIN Branch br ON br.BranchID = c.BranchID ";



    private BookCopy mapRow(ResultSet rs) throws SQLException {
        return new BookCopy(rs.getInt("CopyID"), rs.getInt("BookID"), rs.getString("Title"),
                rs.getInt("BranchID"), rs.getString("BranchName"), rs.getBoolean("Available"));
    }


    //CREATE - returns new CopyID
    public int addCopy(int bookId, int branchId) throws SQLException {
        String sql = "INSERT INTO BookCopy (BookID, BranchID) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, bookId);
            ps.setInt(2, branchId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }


    //READ - every copy
    public List<BookCopy> getAllCopies() throws SQLException {
        String sql = SELECT_COPIES + "ORDER BY b.Title, br.Name";
        List<BookCopy> copies = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                copies.add(mapRow(rs));
            }
        }
        return copies;
    }


    //READ - check which branches have this book
    public List<BookCopy> getCopiesByBook(int bookId) throws SQLException {
        String sql = SELECT_COPIES + "WHERE c.BookID = ? ORDER BY br.Name";
        List<BookCopy> copies = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    copies.add(mapRow(rs));
                }
            }
        }
        return copies;
    }


    //READ - one copy
    public BookCopy getCopyById(int copyId) throws SQLException {
        String sql = SELECT_COPIES + "WHERE c.CopyID = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, copyId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }


    //UPDATE - move copy to another branch
    public boolean moveCopy(int copyId, int newBranchId) throws SQLException {
        String sql = "UPDATE BookCopy SET BranchID = ? WHERE CopyID = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newBranchId);
            ps.setInt(2, copyId);
            return ps.executeUpdate() > 0;
        }
    }


    //DELETE
    public boolean deleteCopy(int copyId) throws SQLException {
        String sql = "DELETE FROM BookCopy WHERE CopyID = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, copyId);
            return ps.executeUpdate() > 0;
        }
    }


}
