package smartcampus.controller;

import java.io.File;
import java.util.List;
import smartcampus.dao.StudentDAO;
import smartcampus.model.Student;
import smartcampus.util.CampusException;
import smartcampus.util.FileExportUtil;
import smartcampus.util.ValidationUtil;

/**
 * Controller coordinating Student Management validation, DAO calls, and CSV export.
 */
public class StudentController {
    private final StudentDAO studentDAO = new StudentDAO();

    public List<Student> getAllStudents() throws CampusException {
        return studentDAO.findAll();
    }

    public List<Student> searchStudents(String keyword) throws CampusException {
        if (ValidationUtil.isBlank(keyword)) {
            return studentDAO.findAll();
        }
        return studentDAO.search(keyword);
    }

    public void addStudent(Student student, String actorUsername) throws CampusException {
        validateStudent(student);
        studentDAO.create(student);
        FileExportUtil.logActivity(actorUsername, "Added student " + student.getStudentId());
    }

    public void updateStudent(Student student, String actorUsername) throws CampusException {
        validateStudent(student);
        studentDAO.update(student);
        FileExportUtil.logActivity(actorUsername, "Updated student " + student.getStudentId());
    }

    public void deleteStudent(String studentId, String actorUsername) throws CampusException {
        ValidationUtil.requireNonBlank(studentId, "Student ID");
        studentDAO.delete(studentId);
        FileExportUtil.logActivity(actorUsername, "Deleted student " + studentId);
    }

    public void exportCsv(File targetFile, String actorUsername) throws CampusException {
        List<Student> students = studentDAO.findAll();
        FileExportUtil.exportStudentsToCsv(students, targetFile);
        FileExportUtil.logActivity(actorUsername, "Exported " + students.size() + " students to " + targetFile.getName());
    }

    private void validateStudent(Student s) throws CampusException {
        ValidationUtil.validateStudentId(s.getStudentId());
        ValidationUtil.requireNonBlank(s.getName(), "Student Name");
        ValidationUtil.requireNonBlank(s.getDepartment(), "Department");
        ValidationUtil.validateYear(s.getYear());
        ValidationUtil.validateEmail(s.getEmail());
        ValidationUtil.validatePhone(s.getPhoneNumber());
    }
}
