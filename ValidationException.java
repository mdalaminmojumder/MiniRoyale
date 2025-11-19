/**
 * ValidationException - Exception thrown when validation fails
 * Used for input validation errors (invalid username, email, password, etc.)
 */
public class ValidationException extends GameException {
    // Constructor that takes a message
    public ValidationException(String message) {
        super(message); // Call parent GameException constructor
    }
    
    // Constructor that takes a message and a cause
    public ValidationException(String message, Throwable cause) {
        super(message, cause); // Call parent GameException constructor with cause
    }
}

