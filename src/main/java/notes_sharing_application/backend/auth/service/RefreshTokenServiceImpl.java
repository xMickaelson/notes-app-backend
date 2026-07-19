package notes_sharing_application.backend.auth.service;

import jakarta.transaction.Transactional;
import notes_sharing_application.backend.auth.entity.RefreshToken;
import notes_sharing_application.backend.auth.repository.RefreshTokenRepository;
import notes_sharing_application.backend.exception.InvalidRefreshTokenException;
import notes_sharing_application.backend.exception.RefreshTokenExpiredException;
import notes_sharing_application.backend.user.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class RefreshTokenServiceImpl implements RefreshTokenService {
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Value("${refresh.token.expiration}")
    private long refreshTokenExpiration;

    @Override
    public RefreshToken createRefreshToken(User user) {
        RefreshToken refreshToken = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .expiryDate(LocalDateTime.now().plusSeconds(refreshTokenExpiration))
                .revoked(false)
                .user(user)
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    public RefreshToken verifyRefreshToken(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(RefreshTokenExpiredException::new);

        if (refreshToken.isRevoked()) {
            throw new InvalidRefreshTokenException();
        }

        if (refreshToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RefreshTokenExpiredException();
        }
        return refreshToken;
    }

    @Override
    public void revokeRefreshToken(String token) {
        RefreshToken refreshToken = verifyRefreshToken(token);
        refreshToken.setRevoked(true);

        refreshTokenRepository.save(refreshToken);
    }

    @Override
    public void revokeAllUserTokens(User user) {
        List<RefreshToken> refreshTokens = refreshTokenRepository.findByUser(user);
        refreshTokens.forEach(token -> token.setRevoked(true));

        refreshTokenRepository.saveAll(refreshTokens);
    }

    @Override
    @Transactional
    public RefreshToken rotateRefreshToken(String oldToken) {
        RefreshToken existingRefreshToken = verifyRefreshToken(oldToken);
        existingRefreshToken.setRevoked(true);

        refreshTokenRepository.save(existingRefreshToken);
        return createRefreshToken(existingRefreshToken.getUser());
    }
}
