package vn.aerp.autherpservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import vn.aerp.autherpservice.dto.request.LoginRequest;
import vn.aerp.autherpservice.dto.request.RegisterRequest;
import vn.aerp.autherpservice.dto.response.AuthResponse;
import vn.aerp.autherpservice.dto.response.UserResponse;
import vn.aerp.autherpservice.exception.UnauthorizedException;
import vn.aerp.autherpservice.exception.UserAlreadyExistsException;
import vn.aerp.autherpservice.model.Role;
import vn.aerp.autherpservice.model.UserAuth;
import vn.aerp.autherpservice.repository.RoleRepository;
import vn.aerp.autherpservice.repository.UserAuthRepository;
import vn.aerp.autherpservice.security.JwtTokenProvider;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserAuthRepository userAuthRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private AuditService auditService;

    public AuthResponse login(LoginRequest loginRequest, String ipAddress, String userAgent) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            UserAuth userAuth = userAuthRepository.findByUsername(loginRequest.getUsername())
                    .orElseThrow(() -> new UnauthorizedException("User not found"));

            // Update last login
            userAuth.setLastLogin(System.currentTimeMillis());
            userAuthRepository.save(userAuth);

            // Log successful login
            auditService.logAuthAction(userAuth.getId(), userAuth.getUsername(), "LOGIN", 
                    "SUCCESS", ipAddress, userAgent, "User logged in successfully");

            String accessToken = jwtTokenProvider.generateToken(authentication);
            var refreshToken = refreshTokenService.createRefreshToken(userAuth.getUsername());

            return AuthResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken.getToken())
                    .tokenType("Bearer")
                    .expiresIn(86400000L) // 24 hours
                    .user(buildUserResponse(userAuth))
                    .build();
        } catch (Exception ex) {
            log.error("Login failed for user: {}", loginRequest.getUsername());
            auditService.logAuthAction(null, loginRequest.getUsername(), "LOGIN", 
                    "FAILURE", ipAddress, userAgent, "Login failed: " + ex.getMessage());
            throw new UnauthorizedException("Invalid username or password");
        }
    }

    public AuthResponse register(RegisterRequest registerRequest, String ipAddress, String userAgent) {
        if (userAuthRepository.existsByUsername(registerRequest.getUsername())) {
            throw new UserAlreadyExistsException("Username is already taken");
        }

        if (userAuthRepository.existsByEmail(registerRequest.getEmail())) {
            throw new UserAlreadyExistsException("Email is already registered");
        }

        UserAuth userAuth = new UserAuth();
        userAuth.setUsername(registerRequest.getUsername());
        userAuth.setEmail(registerRequest.getEmail());
        userAuth.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        userAuth.setFirstName(registerRequest.getFirstName());
        userAuth.setLastName(registerRequest.getLastName());
        userAuth.setEnabled(true);
        userAuth.setIsAccountNonExpired(true);
        userAuth.setIsAccountNonLocked(true);
        userAuth.setIsCredentialsNonExpired(true);

        // Assign USER role by default
        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> {
                    Role newRole = new Role();
                    newRole.setName("ROLE_USER");
                    newRole.setDescription("Standard user role");
                    return roleRepository.save(newRole);
                });

        userAuth.setRoles(new HashSet<>(Collections.singletonList(userRole)));
        UserAuth savedUser = userAuthRepository.save(userAuth);

        log.info("New user registered: {}", savedUser.getUsername());
        auditService.logAuthAction(savedUser.getId(), savedUser.getUsername(), "REGISTER", 
                "SUCCESS", ipAddress, userAgent, "User registered successfully");

        String accessToken = jwtTokenProvider.generateTokenFromUsername(savedUser.getUsername());
        var refreshToken = refreshTokenService.createRefreshToken(savedUser.getUsername());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .tokenType("Bearer")
                .expiresIn(86400000L)
                .user(buildUserResponse(savedUser))
                .build();
    }

    public AuthResponse refreshToken(String refreshTokenRequest) {
        var refreshToken = refreshTokenService.verifyRefreshToken(refreshTokenRequest);

        String username = refreshToken.getUser().getUsername();
        String newAccessToken = jwtTokenProvider.generateTokenFromUsername(username);

        UserAuth userAuth = userAuthRepository.findByUsername(username)
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshTokenRequest)
                .tokenType("Bearer")
                .expiresIn(86400000L)
                .user(buildUserResponse(userAuth))
                .build();
    }

    public void logout(String username) {
        refreshTokenService.deleteRefreshToken(username);
        SecurityContextHolder.clearContext();
        log.info("User logged out: {}", username);
    }

    public UserResponse getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        UserAuth userAuth = userAuthRepository.findByUsername(username)
                .orElseThrow(() -> new UnauthorizedException("User not found"));
        return buildUserResponse(userAuth);
    }

    private UserResponse buildUserResponse(UserAuth userAuth) {
        Set<String> roles = userAuth.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        return UserResponse.builder()
                .id(userAuth.getId())
                .username(userAuth.getUsername())
                .email(userAuth.getEmail())
                .firstName(userAuth.getFirstName())
                .lastName(userAuth.getLastName())
                .enabled(userAuth.getEnabled())
                .roles(roles)
                .createdAt(userAuth.getCreatedAt())
                .lastLogin(userAuth.getLastLogin())
                .build();
    }
}

