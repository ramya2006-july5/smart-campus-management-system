package smartcampus.model;

/**
 * Student entity extending abstract Person.
 * Demonstrates Inheritance, Encapsulation, Constructors, and Method Overriding.
 */
public class Student extends Person {
    private String studentId;
    private String department;
    private int year;
    private String phoneNumber;

    public Student() {
        super();
    }

    public Student(String studentId, String name, String department, int year, String email, String phoneNumber) {
        super(name, email);
        this.studentId = studentId;
        this.department = department;
        this.year = year;
        this.phoneNumber = phoneNumber;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getName() {
        return getFullName();
    }

    public void setName(String name) {
        setFullName(name);
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @Override
    public String getDisplaySummary() {
        return String.format("%s · %s (Year %d)", getName(), department, year);
    }

    @Override
    public String toString() {
        return studentId + " - " + getName();
    }
}
