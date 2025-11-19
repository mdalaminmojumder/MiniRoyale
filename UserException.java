/**
 * UserException - Exception thrown when user-related operations fail
 * Used for login errors, registration errors, validation errors, etc.
 */
public class UserException extends GameException {
    // Constructor that takes a message
    public UserException(String message) {
        super(message); // Call parent GameException constructor
    }
    
    // Constructor that takes a message and a cause
    public UserException(String message, Throwable cause) {
        super(message, cause); // Call parent GameException constructor with cause
    }
}

