package vn.aerp.autherpservice.repository;

import vn.aerp.autherpservice.model.RefreshToken;
import vn.aerp.autherpservice.model.UserAuth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);

    Optional<RefreshToken> findByUser(UserAuth user);

    void deleteByUser(UserAuth user);

    void deleteByUserAndRevoked(UserAuth user, Boolean revoked);
}

