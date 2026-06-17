package com.sms.dao;

import DBConnection.DBConnection;
import com.sms.model.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    private Connection getConnection() throws SQLException {
        return DBConnection.getConnection();
    }

    /**
     * ADDS NEW PROFILE RECORD: Pulls properties via getId() and getUsername()
     * parameters.
     */
    public void insertUser(User user) throws SQLException {
        String sql = "INSERT INTO Users (user_id, name, email, phone_number, role, password) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getId());          // Maps your model 'id' down to database user_id column
            ps.setString(2, user.getUsername());    // Maps your model 'username' to database name column
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPhoneNumber());
            ps.setString(5, user.getRoles());
            ps.setString(6, user.getPassword());
            ps.executeUpdate();
        }
    }

    /**
     * SAVES PROFILE UPDATES: Replaces outdated row information fields matching
     * chosen primary index key.
     */
    public boolean updateUser(User user) throws SQLException {
        String sql = "UPDATE Users SET name = ?, email = ?, phone_number = ?, role = ?, password = ? WHERE user_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());    // database name column
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhoneNumber());
            ps.setString(4, user.getRoles());
            ps.setString(5, user.getPassword());
            ps.setString(6, user.getId());          // WHERE user_id constraint

            return ps.executeUpdate() > 0;
        }
    }

    /**
     * SELECTS INDIVIDUAL USER ROW: Constructs clean instances out of your
     * database data matrix row results.
     */
    public User selectUser(String userId) throws SQLException {
        String sql = "SELECT * FROM Users WHERE user_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Synchronized directly with User(UserId, Username, Email, phoneNumber, roles, password)
                    return new User(
                            rs.getString("user_id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("phone_number"),
                            rs.getString("role"),
                            rs.getString("password")
                    );
                }
            }
        }
        return null;
    }

    /**
     * GATHERS ALL ACTIVE USERS LIST: Displays complete records directly onto
     * your administrative dashboard view tables.
     */
    public List<User> selectAllUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM Users";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                users.add(new User(
                        rs.getString("user_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone_number"),
                        rs.getString("role"),
                        rs.getString("password")
                ));
            }
        }
        return users;
    }

    /**
     * REMOVES SELECTED PROFILE: Instantly purges chosen row configuration
     * records out of system tables.
     */
    public boolean deleteUser(String userId) throws SQLException {
        String sql = "DELETE FROM Users WHERE user_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, userId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * VALIDATE USER LOGIN: Checks credential maps against database table
     * arrays. Reconstructs the complete User bean if a matching row is
     * discovered.
     */
    public User validateUser(String userId, String password) throws SQLException {
        String sql = "SELECT * FROM Users WHERE user_id = ? AND password = ?";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, userId);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Instantiates matching your User.java bean definition constructors explicitly:
                    // User(id, username, email, phoneNumber, roles, password)
                    return new User(
                            rs.getString("user_id"), // id
                            rs.getString("name"), // username
                            rs.getString("email"), // email
                            rs.getString("phone_number"), // phoneNumber
                            rs.getString("role"), // roles
                            rs.getString("password") // password
                    );
                }
            }
        }
        return null; // Credential alignment mismatch, returns null safely
    }
}
