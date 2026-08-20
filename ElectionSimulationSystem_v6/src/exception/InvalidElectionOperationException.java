package exception;

/** Thrown for invalid operations such as duplicate IDs or bad input state. */
public class InvalidElectionOperationException extends Exception {
    public InvalidElectionOperationException(String message) {
        super(message);
    }
}
