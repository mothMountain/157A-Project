package dao;

import db.DBConnection;
import model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BranchDAO {

    private Branch mapRow(ResultSet rs) throws SQLException {
        return new Branch(rs.getInt("BranchID"), rs.getString("Name"),
                rs.getString("Address"), rs.getString("Phone"));
    }

    //CREATE
    public void addBranch(String name, String address, String phone) throws SQLException {
        String sql = "INSERT INTO Branch (Name, Address, Phone) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, name);
            ps.setString(2, address);
            ps.setString(3, phone);
            ps.executeUpdate();
        }
    }

    //READ - add branches
    public List<Branch> getAllBranches() throws SQLException {
        String sql = "SELECT BranchID, Name, Address, Phone FROM Branch ORDER BY Name";
        List<Branch> branches = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                branches.add(mapRow(rs));
            }
        }
        return branches;
    }


    //READ - search by name or address
    public List<Branch> searchBranches(String keyword) throws SQLException {
        String sql = "SELECT BranchID, Name, Address, Phone FROM Branch WHERE Name LIKE ? OR Address LIKE ? ORDER BY Name";
        List<Branch> branches = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    branches.add(mapRow(rs));
                }
            }
        }
        return branches;
    }

    //UPDATE
    public boolean updateBranch(int branchId, String name, String address, String phone) throws SQLException {
        String sql = "UPDATE Branch SET Name = ?, Address = ?, Phone = ? WHERE BranchID = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, address);
            ps.setString(3, phone);
            ps.setInt(4, branchId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteBranch(int branchId) throws SQLException {
        String sql = "DELETE FROM Branch WHERE BranchID = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, branchId);
            return ps.executeUpdate() > 0;
        }
    }



}
