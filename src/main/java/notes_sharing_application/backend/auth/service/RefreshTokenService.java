package notes_sharing_application.backend.auth.service;

import notes_sharing_application.backend.auth.entity.RefreshToken;
import notes_sharing_application.backend.user.entity.User;
import org.springframework.stereotype.Service;

public interface RefreshTokenService {
    RefreshToken createRefreshToken(User user);

    RefreshToken verifyRefreshToken(String token);

    void revokeRefreshToken(String token);

    void revokeAllUserTokens(User user);

    RefreshToken rotateRefreshToken(String oldToken);
}
