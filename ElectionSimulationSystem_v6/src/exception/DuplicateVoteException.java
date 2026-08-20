package exception;

/** Thrown when a voter who has already voted attempts to vote again. */
public class DuplicateVoteException extends Exception {
    public DuplicateVoteException(String message) {
        super(message);
    }
}
