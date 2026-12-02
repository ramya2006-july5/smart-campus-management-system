package smartcampus.util;

import java.util.regex.Pattern;

/**
 * Input validation helpers for forms and controllers.
 */
public final class ValidationUtil {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9+\\-()\\s]{7,20}$");
    private static final Pattern STUDENT_ID_PATTERN =
            Pattern.compile("^[A-Za-z0-9\\-]{3,20}$");

    private ValidationUtil() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static void requireNonBlank(String value, String fieldName) throws CampusException {
        if (isBlank(value)) {
            throw new CampusException(fieldName + " cannot be empty.");
        }
    }

    public static void validateEmail(String email) throws CampusException {
        requireNonBlank(email, "Email");
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new CampusException("Invalid email format: " + email);
        }
    }

    public static void validatePhone(String phone) throws CampusException {
        requireNonBlank(phone, "Phone Number");
        if (!PHONE_PATTERN.matcher(phone.trim()).matches()) {
            throw new CampusException("Phone number must be 7-20 valid digits/symbols.");
        }
    }

    public static void validateStudentId(String studentId) throws CampusException {
        requireNonBlank(studentId, "Student ID");
        if (!STUDENT_ID_PATTERN.matcher(studentId.trim()).matches()) {
            throw new CampusException("Student ID must be 3-20 alphanumeric characters.");
        }
    }

    public static void validateYear(int year) throws CampusException {
        if (year < 1 || year > 6) {
            throw new CampusException("Year must be between 1 and 6.");
        }
    }
}
