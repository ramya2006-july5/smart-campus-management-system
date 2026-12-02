package smartcampus.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import smartcampus.database.DatabaseConnection;
import smartcampus.model.Skill;
import smartcampus.util.CampusException;

/**
 * JDBC DAO for peer Skill Sharing listings.
 */
public class SkillDAO implements CrudDAO<Skill, Integer> {

    @Override
    public void create(Skill skill) throws CampusException {
        String sql = "INSERT INTO skills (skill_name, category, description, student_name, contact_details, posted_by_user_id) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, skill.getSkillName());
            ps.setString(2, skill.getCategory().name());
            ps.setString(3, skill.getDescription());
            ps.setString(4, skill.getStudentName());
            ps.setString(5, skill.getContactDetails());
            if (skill.getPostedByUserId() != null) {
                ps.setInt(6, skill.getPostedByUserId());
            } else {
                ps.setNull(6, Types.INTEGER);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new CampusException("Failed to post skill: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Skill> findAll() throws CampusException {
        String sql = "SELECT * FROM skills ORDER BY skill_id DESC";
        List<Skill> skills = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                skills.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new CampusException("Failed to load skills: " + e.getMessage(), e);
        }
        return skills;
    }

    @Override
    public void update(Skill skill) throws CampusException {
        String sql = "UPDATE skills SET skill_name = ?, category = ?, description = ?, student_name = ?, contact_details = ? "
                   + "WHERE skill_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, skill.getSkillName());
            ps.setString(2, skill.getCategory().name());
            ps.setString(3, skill.getDescription());
            ps.setString(4, skill.getStudentName());
            ps.setString(5, skill.getContactDetails());
            ps.setInt(6, skill.getSkillId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new CampusException("Failed to update skill: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(Integer skillId) throws CampusException {
        String sql = "DELETE FROM skills WHERE skill_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, skillId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new CampusException("Failed to delete skill: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Skill> search(String keyword) throws CampusException {
        String sql = "SELECT * FROM skills WHERE skill_name LIKE ? OR description LIKE ? OR student_name LIKE ? "
                   + "ORDER BY skill_id DESC";
        List<Skill> skills = new ArrayList<>();
        String pattern = "%" + keyword.trim() + "%";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    skills.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new CampusException("Skill search failed: " + e.getMessage(), e);
        }
        return skills;
    }

    private Skill mapRow(ResultSet rs) throws SQLException {
        int userIdVal = rs.getInt("posted_by_user_id");
        Integer userId = rs.wasNull() ? null : userIdVal;
        return new Skill(
                rs.getInt("skill_id"),
                rs.getString("skill_name"),
                Skill.Category.valueOf(rs.getString("category")),
                rs.getString("description"),
                rs.getString("student_name"),
                rs.getString("contact_details"),
                userId
        );
    }
}
