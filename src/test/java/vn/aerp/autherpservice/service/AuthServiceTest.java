package vn.aerp.autherpservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @BeforeEach
    public void setup() {
        // Setup test data if needed
    }

    @Test
    public void testAuthServiceBean() {
        assertNotNull(authService);
    }
}

