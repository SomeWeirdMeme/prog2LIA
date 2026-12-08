/** Used when a teaching assignment breaks a rule. */
public class InvalidTeachingAssignmentException extends RuntimeException {
    public InvalidTeachingAssignmentException(String message) {
        super(message);
    }
}
