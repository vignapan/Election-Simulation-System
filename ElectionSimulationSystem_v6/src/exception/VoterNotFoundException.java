package exception;

/** Thrown when a voter ID does not exist in the registry. */
public class VoterNotFoundException extends Exception {
    public VoterNotFoundException(String message) {
        super(message);
    }
}
