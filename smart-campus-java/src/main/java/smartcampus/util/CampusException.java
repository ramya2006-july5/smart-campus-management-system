package smartcampus.util;

/**
 * Custom checked exception for data access, validation, and file I/O errors.
 * Demonstrates Exception Handling in the Smart Campus Management System.
 */
public class CampusException extends Exception {
    public CampusException(String message) {
        super(message);
    }

    public CampusException(String message, Throwable cause) {
        super(message, cause);
    }
}
