/**
 * FileException - Exception thrown when file operations fail
 * Extends GameException to be part of the game exception hierarchy
 */
public class FileException extends GameException {
    // Constructor that takes a message
    public FileException(String message) {
        super(message); // Call parent GameException constructor
    }
    
    // Constructor that takes a message and a cause
    public FileException(String message, Throwable cause) {
        super(message, cause); // Call parent GameException constructor with cause
    }
}

