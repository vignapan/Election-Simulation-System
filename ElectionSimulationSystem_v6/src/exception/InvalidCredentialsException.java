package exception;

/** Thrown when a login attempt (admin or voter) fails — bad ID or bad password. */
public class InvalidCredentialsException extends Exception {
    public InvalidCredentialsException(String message) {
        super(message);
    }
}
