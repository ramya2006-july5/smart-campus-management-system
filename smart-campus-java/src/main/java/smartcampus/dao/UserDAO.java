package smartcampus.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import smartcampus.database.DatabaseConnection;
import smartcampus.model.User;
import smartcampus.util.CampusException;

/**
 * Data Access Object for user authentication records.
 */
public class UserDAO {
    public User findByUsername(String username) throws CampusException {
        String sql = "SELECT user_id, username, password_hash, full_name, role, linked_student_id "
                   + "FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("password_hash"),
                            rs.getString("full_name"),
                            User.Role.valueOf(rs.getString("role")),
                            rs.getString("linked_student_id")
                    );
                }
                return null;
            }
        } catch (SQLException e) {
            throw new CampusException("Failed to fetch user account: " + e.getMessage(), e);
        }
    }

    public void createUser(User user) throws CampusException {
        String sql = "INSERT INTO users (username, password_hash, full_name, role, linked_student_id) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getRole().name());
            ps.setString(5, user.getLinkedStudentId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new CampusException("Unable to create user: " + e.getMessage(), e);
        }
    }
}
