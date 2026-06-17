/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sms.dao;

/**
 *
 * @author User
 */
import DBConnection.DBConnection;
import com.sms.model.Supplier;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SupplierDAO {

    private Connection getConnection() throws SQLException {
        return DBConnection.getConnection();
    }

    // CHECK DUPLICATE
    public boolean isIdDuplicate(String id) {
        boolean exists = false;
        String sql = "SELECT supplier_id FROM Supplier WHERE supplier_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                exists = true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return exists;
    }

    // ADD (INSERT)
    public void insertSupplier(Supplier s) throws SQLException {
        String sql = "INSERT INTO Supplier (supplier_id, supplier_name, supplier_phNumber, supplier_email, supplier_address) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getSupplier_id());
            ps.setString(2, s.getSupplier_name());
            ps.setString(3, s.getSupplier_phNumber());
            ps.setString(4, s.getSupplier_email());
            ps.setString(5, s.getSupplier_address());
            ps.executeUpdate();
        }
    }

    // VIEW ALL
    public List<Supplier> selectAllSuppliers() {
        List<Supplier> suppliers = new ArrayList<>();
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM Supplier")) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                suppliers.add(new Supplier(rs.getString("supplier_id"), rs.getString("supplier_name"),
                        rs.getString("supplier_phNumber"), rs.getString("supplier_email"),
                        rs.getString("supplier_address")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return suppliers;
    }

    // SELECT ONE (FOR UPDATE)
    public Supplier selectSupplier(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }

        Supplier s = null;
        String sql = "SELECT * FROM Supplier WHERE UPPER(supplier_id) = ?";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    s = new Supplier(
                            rs.getString("supplier_id"),
                            rs.getString("supplier_name"),
                            rs.getString("supplier_phNumber"),
                            rs.getString("supplier_email"),
                            rs.getString("supplier_address")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return s;
    }

    // UPDATE
    public boolean updateSupplier(Supplier s) {
        String sql = "UPDATE Supplier SET supplier_name=?, supplier_phNumber=?, supplier_email=?, supplier_address=? WHERE supplier_id=?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getSupplier_name());
            ps.setString(2, s.getSupplier_phNumber());
            ps.setString(3, s.getSupplier_email());
            ps.setString(4, s.getSupplier_address());
            ps.setString(5, s.getSupplier_id());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // DELETE
    public boolean deleteSupplier(String id) {
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement("DELETE FROM Supplier WHERE supplier_id = ?")) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public String generateNextSupplierId() throws SQLException {
        String sql = "SELECT supplier_id FROM Supplier ORDER BY supplier_id DESC LIMIT 1";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                String lastId = rs.getString("supplier_id"); // e.g., "S00001"
                // Extract the numbers after the 'S'
                int numericPart = Integer.parseInt(lastId.substring(1));
                int nextIdNum = numericPart + 1;
                // Format back to 'S' followed by 5 digits padded with zeros
                return String.format("S%05d", nextIdNum);
            } else {
                return "S00001"; // Starting point if the table is completely empty
            }
        }
    }

    public List<Supplier> selectSuppliersByState(String state) throws SQLException {
        List<Supplier> list = new ArrayList<>();
        // Query check if the state name exists anywhere inside the address column string
        String sql = "SELECT * FROM Supplier WHERE UPPER(supplier_address) LIKE ? ORDER BY supplier_id ASC";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + state.toUpperCase() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Supplier(
                            rs.getString("supplier_id"),
                            rs.getString("supplier_name"),
                            rs.getString("supplier_phNumber"),
                            rs.getString("supplier_email"),
                            rs.getString("supplier_address")
                    ));
                }
            }
        }
        return list;
    }
}
