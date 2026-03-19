package vn.aerp.autherpservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.aerp.autherpservice.security.JwtTokenProvider;


@Service
@Slf4j
public class JwtService {

    @Autowired
    private JwtTokenProvider jwtTokenProvider;


    public String extractUsername(String token) {
        return jwtTokenProvider.getUsernameFromToken(token);
    }

    public Long extractExpirationTime(String token) {
        return jwtTokenProvider.getExpirationTimeFromToken(token);
    }

    public Boolean isTokenExpired(String token) {
        try {
            return extractExpirationTime(token) < System.currentTimeMillis();
        } catch (Exception e) {
            log.error("Error checking token expiration: {}", e.getMessage());
            return true;
        }
    }

    public Boolean validateToken(String token) {
        return jwtTokenProvider.validateToken(token);
    }

    public String getClaim(String token, String claimName) {
        try {
            if (!validateToken(token)) {
                return null;
            }
            // Note: Extract additional claims as needed
            // For now, we primarily use subject (username) from the token
            String username = extractUsername(token);
            return username;
        } catch (Exception e) {
            log.error("Error extracting claim {} from token: {}", claimName, e.getMessage());
            return null;
        }
    }
}

