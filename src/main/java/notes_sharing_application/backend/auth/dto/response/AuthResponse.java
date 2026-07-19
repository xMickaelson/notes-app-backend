package notes_sharing_application.backend.auth.dto.response;

public record AuthResponse(
        String accessToken,
        String refreshToken
) {
}
