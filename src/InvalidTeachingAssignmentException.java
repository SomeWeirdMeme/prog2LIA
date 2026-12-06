/** Thrown when a teaching assignment request breaks a rule. */
public class InvalidTeachingAssignmentException extends RuntimeException {
    public InvalidTeachingAssignmentException(String message) {
        super(message);
    }
}
