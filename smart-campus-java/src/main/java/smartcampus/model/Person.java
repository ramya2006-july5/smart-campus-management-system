package smartcampus.model;

/**
 * Abstract base class representing a campus person.
 * Demonstrates Abstraction, Encapsulation, Constructors, and Polymorphism.
 */
public abstract class Person {
    private String fullName;
    private String email;

    protected Person() {
    }

    protected Person(String fullName, String email) {
        this.fullName = fullName;
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Polymorphic summary string implemented differently by User and Student subclasses.
     */
    public abstract String getDisplaySummary();
}
