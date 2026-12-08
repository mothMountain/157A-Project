package dao;

import db.DBConnection;
import model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {

    //INSERT
    public void addMember(String name, String contact) throws SQLException {
        String sql = "INSERT INTO Members (Name, Contact) Values (?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, contact);
            ps.executeUpdate();
        }
    }

    //SELECT
    public List<Member> getAllMembers() throws SQLException {
        String sql = "SELECT MemberID, Name, Contact FROM Members ORDER BY MemberID";
        List<Member> members = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                members.add(new Member(rs.getInt("MemberId"), rs.getString("Name"),
                        rs.getString("Contact")));
            }
        }
        return members;
    }

    public List<Member> searchMembers(String keyword) throws SQLException {
        String sql = "SELECT MemberID, Name, Contact FROM Members WHERE Name LIKE ? OR Contact LIKE ?";
        List<Member> members = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    members.add(new Member(rs.getInt("MemberId"), rs.getString("Name"), rs.getString("Contact")));
                }
            }
        }
        return members;
    }


    //UPDATE
    public boolean updateMember(int memberId, String newName, String newContact) throws SQLException {
        String sql = "UPDATE Members SET Name = ?, Contact = ? WHERE MemberID = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, newName);
            ps.setString(2, newContact);
            ps.setInt(3, memberId);
            return ps.executeUpdate() > 0;
        }
    }

    //DELETE
    public boolean deleteMember(int memberId) throws SQLException {
        String sql = "DELETE FROM Members WHERE MemberID = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setInt(1, memberId);
            return ps.executeUpdate() > 0;
        }
    }


}
