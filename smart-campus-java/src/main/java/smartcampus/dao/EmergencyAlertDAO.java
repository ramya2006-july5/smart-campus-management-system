package smartcampus.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import smartcampus.database.DatabaseConnection;
import smartcampus.model.EmergencyAlert;
import smartcampus.util.CampusException;

/**
 * JDBC DAO for Emergency Alerts.
 */
public class EmergencyAlertDAO implements CrudDAO<EmergencyAlert, Integer> {

    @Override
    public void create(EmergencyAlert alert) throws CampusException {
        String sql = "INSERT INTO emergency_alerts (title, description, alert_date, priority, created_by_user_id) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, alert.getTitle());
            ps.setString(2, alert.getDescription());
            ps.setDate(3, Date.valueOf(alert.getAlertDate()));
            ps.setString(4, alert.getPriority().name());
            if (alert.getCreatedByUserId() != null) {
                ps.setInt(5, alert.getCreatedByUserId());
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new CampusException("Failed to publish emergency alert: " + e.getMessage(), e);
        }
    }

    @Override
    public List<EmergencyAlert> findAll() throws CampusException {
        String sql = "SELECT * FROM emergency_alerts "
                   + "ORDER BY FIELD(priority, 'HIGH', 'MEDIUM', 'LOW'), alert_date DESC, alert_id DESC";
        List<EmergencyAlert> alerts = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                alerts.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new CampusException("Failed to load emergency alerts: " + e.getMessage(), e);
        }
        return alerts;
    }

    @Override
    public void update(EmergencyAlert alert) throws CampusException {
        String sql = "UPDATE emergency_alerts SET title = ?, description = ?, alert_date = ?, priority = ? "
                   + "WHERE alert_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, alert.getTitle());
            ps.setString(2, alert.getDescription());
            ps.setDate(3, Date.valueOf(alert.getAlertDate()));
            ps.setString(4, alert.getPriority().name());
            ps.setInt(5, alert.getAlertId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new CampusException("Failed to update alert: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(Integer alertId) throws CampusException {
        String sql = "DELETE FROM emergency_alerts WHERE alert_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, alertId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new CampusException("Failed to delete alert: " + e.getMessage(), e);
        }
    }

    @Override
    public List<EmergencyAlert> search(String keyword) throws CampusException {
        String sql = "SELECT * FROM emergency_alerts WHERE title LIKE ? OR description LIKE ? "
                   + "ORDER BY FIELD(priority, 'HIGH', 'MEDIUM', 'LOW'), alert_date DESC";
        List<EmergencyAlert> alerts = new ArrayList<>();
        String pattern = "%" + keyword.trim() + "%";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    alerts.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new CampusException("Alert search failed: " + e.getMessage(), e);
        }
        return alerts;
    }

    private EmergencyAlert mapRow(ResultSet rs) throws SQLException {
        int userIdVal = rs.getInt("created_by_user_id");
        Integer userId = rs.wasNull() ? null : userIdVal;
        return new EmergencyAlert(
                rs.getInt("alert_id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getDate("alert_date").toLocalDate(),
                EmergencyAlert.Priority.valueOf(rs.getString("priority")),
                userId
        );
    }
}
