package exception;

/** Thrown when a candidate ID does not exist in the registry. */
public class CandidateNotFoundException extends Exception {
    public CandidateNotFoundException(String message) {
        super(message);
    }
}
