package com.shopping.dao;

import com.shopping.model.User;
import com.shopping.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    public boolean register(User user) throws Exception {
        String sql = "INSERT INTO users(full_name,email,password_hash,role) VALUES(?,?,?,?)";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPassword());
            statement.setString(4, user.getRole());
            return statement.executeUpdate() == 1;
        } catch (SQLException exception) {
            if ("23000".equals(exception.getSQLState())) return false;
            throw exception;
        }
    }

    public User findByEmail(String email) throws Exception {
        String sql = "SELECT id,full_name AS name,email,password_hash,role FROM users WHERE email=?";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    User user = map(result);
                    user.setPassword(result.getString("password_hash"));
                    return user;
                }
            }
        }
        return null;
    }

    public void updatePasswordHash(int userId, String passwordHash) throws Exception {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("UPDATE users SET password_hash=? WHERE id=?")) {
            statement.setString(1, passwordHash);
            statement.setInt(2, userId);
            if (statement.executeUpdate() != 1) throw new SQLException("Unable to upgrade stored password hash");
        }
    }

    public boolean emailExists(String email) throws Exception {
        String sql = "SELECT 1 FROM users WHERE email=?";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) { return result.next(); }
        }
    }

    public List<User> findAllCustomers() throws Exception {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id,full_name AS name,email,role FROM users WHERE role='CUSTOMER' ORDER BY id DESC";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet result = statement.executeQuery()) {
            while (result.next()) users.add(map(result));
        }
        return users;
    }

    private User map(ResultSet result) throws SQLException {
        User user = new User();
        user.setId(result.getInt("id"));
        user.setName(result.getString("name"));
        user.setEmail(result.getString("email"));
        user.setRole(result.getString("role"));
        return user;
    }
}
