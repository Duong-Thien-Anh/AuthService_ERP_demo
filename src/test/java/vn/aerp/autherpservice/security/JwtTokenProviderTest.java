package vn.aerp.autherpservice.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class JwtTokenProviderTest {

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    public void setup() {
        // Setup test data if needed
    }

    @Test
    public void testTokenProvider() {
        assertNotNull(jwtTokenProvider);
    }

    @Test
    public void testGenerateTokenFromUsername() {
        String token = jwtTokenProvider.generateTokenFromUsername("testuser");
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    public void testValidateToken() {
        String token = jwtTokenProvider.generateTokenFromUsername("testuser");
        assertTrue(jwtTokenProvider.validateToken(token));
    }

    @Test
    public void testExtractUsername() {
        String token = jwtTokenProvider.generateTokenFromUsername("testuser");
        String username = jwtTokenProvider.getUsernameFromToken(token);
        assertEquals("testuser", username);
    }
}

