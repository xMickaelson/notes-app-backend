package notes_sharing_application.backend.exception;

public class RefreshTokenExpiredException extends RuntimeException {
    public RefreshTokenExpiredException() {
        super("Refresh token has expired.");
    }

    public RefreshTokenExpiredException(String message) {
        super(message);
    }
}
