package notes_sharing_application.backend.exception;

public class InvalidShareException extends RuntimeException {
    public InvalidShareException(String message) {
        super(message);
    }
}
