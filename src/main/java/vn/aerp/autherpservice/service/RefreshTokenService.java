package vn.aerp.autherpservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import vn.aerp.autherpservice.exception.TokenExpiredException;
import vn.aerp.autherpservice.model.RefreshToken;
import vn.aerp.autherpservice.model.UserAuth;
import vn.aerp.autherpservice.repository.RefreshTokenRepository;
import vn.aerp.autherpservice.repository.UserAuthRepository;
import vn.aerp.autherpservice.security.JwtTokenProvider;

import java.util.Optional;

@Service
@Slf4j
public class RefreshTokenService {

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private UserAuthRepository userAuthRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Value("${app.jwt.refresh-expiration:604800000}")
    private long refreshTokenExpirationMs;

    public RefreshToken createRefreshToken(String username) {
        UserAuth user = userAuthRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found with username: " + username));

        // Revoke old refresh tokens
        refreshTokenRepository.findByUser(user).ifPresent(token -> {
            token.setRevoked(true);
            refreshTokenRepository.save(token);
        });

        String token = jwtTokenProvider.generateRefreshToken(username);
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(token);
        refreshToken.setExpiryDate(System.currentTimeMillis() + refreshTokenExpirationMs);
        refreshToken.setRevoked(false);

        return refreshTokenRepository.save(refreshToken);
    }

    public RefreshToken verifyRefreshToken(String token) {
        Optional<RefreshToken> refreshToken = refreshTokenRepository.findByToken(token);

        if (refreshToken.isEmpty() || !refreshToken.get().isValid()) {
            throw new TokenExpiredException("Refresh token is invalid or expired");
        }

        return refreshToken.get();
    }

    public void revokeRefreshToken(String token) {
        Optional<RefreshToken> refreshToken = refreshTokenRepository.findByToken(token);
        if (refreshToken.isPresent()) {
            refreshToken.get().setRevoked(true);
            refreshTokenRepository.save(refreshToken.get());
        }
    }

    public void deleteRefreshToken(String username) {
        UserAuth user = userAuthRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found with username: " + username));
        refreshTokenRepository.deleteByUser(user);
    }
}

