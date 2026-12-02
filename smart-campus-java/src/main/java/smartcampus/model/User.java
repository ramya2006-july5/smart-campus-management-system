package smartcampus.model;

/**
 * Authenticated account model extending Person.
 */
public class User extends Person {
    public enum Role {
        ADMIN, STUDENT
    }

    private int userId;
    private String username;
    private String passwordHash;
    private Role role;
    private String linkedStudentId;

    public User() {
        super();
    }

    public User(int userId, String username, String passwordHash, String fullName, Role role, String linkedStudentId) {
        super(fullName, "");
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.linkedStudentId = linkedStudentId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getLinkedStudentId() {
        return linkedStudentId;
    }

    public void setLinkedStudentId(String linkedStudentId) {
        this.linkedStudentId = linkedStudentId;
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    @Override
    public String getDisplaySummary() {
        return String.format("%s (%s)", getFullName(), role == Role.ADMIN ? "Administrator" : "Student");
    }
}
