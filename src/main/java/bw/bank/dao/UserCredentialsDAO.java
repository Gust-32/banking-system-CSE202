package bw.bank.dao;

import bw.bank.model.UserCredentials;
import java.sql.*;

public class UserCredentialsDAO {

    public void save(Connection con, UserCredentials u) throws SQLException {
        String sql = "INSERT INTO users VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getRole());
            ps.setString(3, u.getCustomerId());
            ps.setString(4, u.getSalt());
            ps.setString(5, u.getPasswordHash());
            ps.executeUpdate();
        }
    }

    public void save(UserCredentials u) throws SQLException {
        try (Connection con = DatabaseConnection.get()) { save(con, u); }
    }

    public UserCredentials findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection con = DatabaseConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return null;
            return new UserCredentials(rs.getString("username"), rs.getString("role"),
                    rs.getString("customer_id"), rs.getString("salt"), rs.getString("password_hash"));
        }
    }
}
