package dao;

import db.DBConnection;
import model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    private Book mapRow(ResultSet rs) throws SQLException {
        return new Book(rs.getInt("BookId"), rs.getString("Title"),
                rs.getString("Genre"), rs.getString("ISBN"));
    }

    //CREATE
    public void addBook(String title, String genre, String isbn) throws SQLException {
        String sql = "INSERT INTO Books (TITLE, Genre, ISBN) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, title);
            ps.setString(2, genre);
            ps.setString(3, isbn);
            ps.executeUpdate();
        }
    }

    //READ - all books
    public List<Book> getAllBooks() throws SQLException {
        String sql = "SELECT BookID, Title, Genre, ISBN FROM Books ORDER BY Title";
        List<Book> books = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                books.add(mapRow(rs));
            }
        }
        return books;
    }

    //READ - search via title, genre or ISBN
    public List<Book> searchBooks(String keyword) throws SQLException {
        String sql = "SELECT BookID, Title, Genre, ISBN FROM Books WHERE Title LIKE ? OR Genre LIKE ? OR ISBN LIKE ?";
        List<Book> books = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(mapRow(rs));
                }
            }
        }
        return books;
    }

    //READ - one book by exact ISBN (return null if doesn't exist)
    public Book getBookByIsbn(String isbn) throws SQLException {
        String sql = "SELECT BookID, Title, Genre, ISBN FROM Books WHERE ISBN = ?";;
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, isbn);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    //UPDATE
    public boolean updateBook(int bookId, String title, String genre, String isbn) throws SQLException {
        String sql = "UPDATE Books SET Title = ?, Genre = ?, ISBN = ? WHERE BookID = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, genre);
            ps.setString(3, isbn);
            ps.setInt(4, bookId);
            return ps.executeUpdate() > 0;
        }
    }


    //DELETE
    public boolean deleteBook(int bookId) throws SQLException {
        String sql = "DELETE FROM Books WHERE BookID = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;
        }
    }

}
