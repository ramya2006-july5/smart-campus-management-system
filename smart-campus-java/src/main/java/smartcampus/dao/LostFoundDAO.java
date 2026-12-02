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
import smartcampus.model.LostFoundItem;
import smartcampus.util.CampusException;

/**
 * JDBC DAO for Lost & Found reports.
 */
public class LostFoundDAO implements CrudDAO<LostFoundItem, Integer> {

    @Override
    public void create(LostFoundItem item) throws CampusException {
        String sql = "INSERT INTO lost_found (report_type, item_name, description, location, reported_date, contact_info, status, reported_by_user_id) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getReportType().name());
            ps.setString(2, item.getItemName());
            ps.setString(3, item.getDescription());
            ps.setString(4, item.getLocation());
            ps.setDate(5, Date.valueOf(item.getReportedDate()));
            ps.setString(6, item.getContactInfo());
            ps.setString(7, item.getStatus().name());
            if (item.getReportedByUserId() != null) {
                ps.setInt(8, item.getReportedByUserId());
            } else {
                ps.setNull(8, Types.INTEGER);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new CampusException("Failed to submit Lost & Found report: " + e.getMessage(), e);
        }
    }

    @Override
    public List<LostFoundItem> findAll() throws CampusException {
        String sql = "SELECT * FROM lost_found ORDER BY reported_date DESC, item_id DESC";
        List<LostFoundItem> items = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                items.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new CampusException("Failed to fetch Lost & Found items: " + e.getMessage(), e);
        }
        return items;
    }

    @Override
    public void update(LostFoundItem item) throws CampusException {
        String sql = "UPDATE lost_found SET report_type = ?, item_name = ?, description = ?, "
                   + "location = ?, reported_date = ?, contact_info = ?, status = ? WHERE item_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getReportType().name());
            ps.setString(2, item.getItemName());
            ps.setString(3, item.getDescription());
            ps.setString(4, item.getLocation());
            ps.setDate(5, Date.valueOf(item.getReportedDate()));
            ps.setString(6, item.getContactInfo());
            ps.setString(7, item.getStatus().name());
            ps.setInt(8, item.getItemId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new CampusException("Failed to update Lost & Found item: " + e.getMessage(), e);
        }
    }

    public void updateStatus(int itemId, LostFoundItem.Status status) throws CampusException {
        String sql = "UPDATE lost_found SET status = ? WHERE item_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, itemId);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new CampusException("Item ID " + itemId + " not found.");
            }
        } catch (SQLException e) {
            throw new CampusException("Failed to update status: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(Integer itemId) throws CampusException {
        String sql = "DELETE FROM lost_found WHERE item_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new CampusException("Failed to delete item: " + e.getMessage(), e);
        }
    }

    @Override
    public List<LostFoundItem> search(String keyword) throws CampusException {
        String sql = "SELECT * FROM lost_found WHERE item_name LIKE ? OR description LIKE ? OR location LIKE ? "
                   + "ORDER BY reported_date DESC, item_id DESC";
        List<LostFoundItem> items = new ArrayList<>();
        String pattern = "%" + keyword.trim() + "%";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new CampusException("Lost & Found search failed: " + e.getMessage(), e);
        }
        return items;
    }

    private LostFoundItem mapRow(ResultSet rs) throws SQLException {
        int userIdVal = rs.getInt("reported_by_user_id");
        Integer userId = rs.wasNull() ? null : userIdVal;
        return new LostFoundItem(
                rs.getInt("item_id"),
                LostFoundItem.ReportType.valueOf(rs.getString("report_type")),
                rs.getString("item_name"),
                rs.getString("description"),
                rs.getString("location"),
                rs.getDate("reported_date").toLocalDate(),
                rs.getString("contact_info"),
                LostFoundItem.Status.valueOf(rs.getString("status")),
                userId
        );
    }
}
