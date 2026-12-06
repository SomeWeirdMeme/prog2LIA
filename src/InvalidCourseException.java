/** Thrown when course data is missing, invalid, or breaks a course rule. */
public class InvalidCourseException extends RuntimeException {
    public InvalidCourseException(String message) {
        super(message);
    }
}
