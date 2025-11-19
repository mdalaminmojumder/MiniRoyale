/**
 * GameException - Parent exception class for all game-related exceptions
 * This is the base class that all other game exceptions extend from
 */
public class GameException extends Exception {
    // Constructor that takes a message
    public GameException(String message) {
        super(message); // Call parent Exception constructor with the message
    }
    
    // Constructor that takes a message and a cause (another exception)
    public GameException(String message, Throwable cause) {
        super(message, cause); // Call parent Exception constructor with message and cause
    }
}

