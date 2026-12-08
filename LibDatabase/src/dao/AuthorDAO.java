package dao;

import db.DBConnection;
import model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AuthorDAO {

    private Author mapRow(ResultSet rs) throws SQLException {
        return new Author(rs.getInt("AuthorID"), rs.getString("FirstName"),
                rs.getString("LastName"), rs.getString("Bio"));
    }

    //CREATE
    public void addAuthor(String firstName, String lastName, String bio) throws SQLException {
        String sql = "INSERT INTO Authors (FirstName, LastName, Bio) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, firstName);
            ps.setString(2, lastName);
            ps.setString(3, bio);
            ps.executeUpdate();
        }
    }

    //READ - all authors
    public List<Author> getAllAuthors() throws SQLException {
         String sql = "SELECT AuthorID, FirstName, LastName, Bio FROM Authors ORDER BY LastName, FirstName";
         List<Author> authors = new ArrayList<>();
         try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql);
              ResultSet rs = ps.executeQuery()) {
             while (rs.next()) {
                 authors.add(mapRow(rs));
             }
         }
         return authors;
    }


    //READ - search by first or last name
    public List<Author> searchAuthors(String keyword) throws SQLException {
        String sql = "SELECT AuthorID, FirstName, LastName, Bio FROM Authors WHERE FirstName LIKE ? OR LastName LIKE ? ORDER BY LastName, FirstName";
        List<Author> authors = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    authors.add(mapRow(rs));
                }
            }
        }
        return authors;
    }


    //UPDATE
    public boolean updateAuthor(int authorId, String firstName, String lastName, String bio) throws SQLException {
        String sql = "UPDATE Authors SET FirstName = ?, LastName = ?, Bio = ? WHERE AuthorID = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, firstName);
            ps.setString(2, lastName);
            ps.setString(3, bio);
            ps.setInt(4, authorId);
            return ps.executeUpdate() > 0;
        }
    }


    //DELETE
    public boolean deleteAuthor(int authorId) throws SQLException {
        String sql = "DELETE FROM Authors WHERE AuthorID = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, authorId);
            return ps.executeUpdate() > 0;
        }
    }


}
