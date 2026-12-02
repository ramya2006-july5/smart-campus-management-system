package smartcampus.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import smartcampus.database.DatabaseConnection;
import smartcampus.model.Student;
import smartcampus.util.CampusException;

/**
 * JDBC DAO for Student Management CRUD and search operations.
 * Demonstrates Method Overriding (CrudDAO) and Method Overloading (search).
 */
public class StudentDAO implements CrudDAO<Student, String> {

    @Override
    public void create(Student student) throws CampusException {
        String sql = "INSERT INTO students (student_id, name, department, year, email, phone_number) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getStudentId());
            ps.setString(2, student.getName());
            ps.setString(3, student.getDepartment());
            ps.setInt(4, student.getYear());
            ps.setString(5, student.getEmail());
            ps.setString(6, student.getPhoneNumber());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new CampusException("Could not register student (duplicate ID or email?): " + e.getMessage(), e);
        }
    }

    @Override
    public List<Student> findAll() throws CampusException {
        String sql = "SELECT student_id, name, department, year, email, phone_number FROM students ORDER BY name ASC";
        List<Student> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new CampusException("Failed to load students: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void update(Student student) throws CampusException {
        String sql = "UPDATE students SET name = ?, department = ?, year = ?, email = ?, phone_number = ? "
                   + "WHERE student_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getName());
            ps.setString(2, student.getDepartment());
            ps.setInt(3, student.getYear());
            ps.setString(4, student.getEmail());
            ps.setString(5, student.getPhoneNumber());
            ps.setString(6, student.getStudentId());
            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new CampusException("No student found with ID: " + student.getStudentId());
            }
        } catch (SQLException e) {
            throw new CampusException("Failed to update student record: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String studentId) throws CampusException {
        String sql = "DELETE FROM students WHERE student_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new CampusException("No student found with ID: " + studentId);
            }
        } catch (SQLException e) {
            throw new CampusException("Failed to delete student: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Student> search(String keyword) throws CampusException {
        String sql = "SELECT student_id, name, department, year, email, phone_number "
                   + "FROM students WHERE student_id LIKE ? OR name LIKE ? ORDER BY name ASC";
        List<Student> list = new ArrayList<>();
        String pattern = "%" + keyword.trim() + "%";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new CampusException("Student search failed: " + e.getMessage(), e);
        }
        return list;
    }

    /**
     * Overloaded search by department and academic year.
     */
    public List<Student> search(String department, int year) throws CampusException {
        String sql = "SELECT student_id, name, department, year, email, phone_number "
                   + "FROM students WHERE department = ? AND year = ? ORDER BY name ASC";
        List<Student> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, department);
            ps.setInt(2, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new CampusException("Department/Year search failed: " + e.getMessage(), e);
        }
        return list;
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        return new Student(
                rs.getString("student_id"),
                rs.getString("name"),
                rs.getString("department"),
                rs.getInt("year"),
                rs.getString("email"),
                rs.getString("phone_number")
        );
    }
}
