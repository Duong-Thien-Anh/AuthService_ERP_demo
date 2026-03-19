package vn.aerp.autherpservice.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    public void setup() {
        // Setup test data if needed
    }

    @Test
    public void testLoginEndpoint() throws Exception {
        String loginRequest = "{\"username\":\"testuser\",\"password\":\"password123\"}";

        mockMvc.perform(post("/api/auth/login")
                .contentType("application/json")
                .content(loginRequest))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void testRegisterEndpoint() throws Exception {
        String registerRequest = "{\"username\":\"newuser\",\"email\":\"newuser@test.com\"," +
                "\"password\":\"password123\",\"firstName\":\"Test\",\"lastName\":\"User\"}";

        mockMvc.perform(post("/api/auth/register")
                .contentType("application/json")
                .content(registerRequest))
                .andExpect(status().isCreated());
    }
}

