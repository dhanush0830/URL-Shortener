package Shortner.UrlShortner.controller;

import Shortner.UrlShortner.dto.*;
import Shortner.UrlShortner.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller handling user registration, authentication, and session refreshment.
 */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication Manager", description = "Endpoints for managing user accounts registration, logins, and session refreshes.")
public class AuthController {

    private final AuthService authService;

    /**
     * Constructor injection only.
     */
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Registers a new user.
     * Returns HTTP 201 Created on success.
     */
    @PostMapping("/signup")
    @Operation(summary = "Register a new user account", description = "Creates a new user profile with ROLE_USER permissions and returns tokens.")
    public ResponseEntity<ApiResponse<TokenResponse>> signup(@Valid @RequestBody SignupRequest signupRequest) {
        TokenResponse tokenResponse = authService.registerUser(signupRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(tokenResponse, "User registered successfully."));
    }

    /**
     * Authenticates user credentials.
     * Returns HTTP 200 OK on success.
     */
    @PostMapping("/login")
    @Operation(summary = "Authenticate user credentials", description = "Authenticates credentials and returns a short-lived access token along with a refresh token.")
    public ResponseEntity<ApiResponse<TokenResponse>> login(@Valid @RequestBody LoginRequest loginRequest) {
        TokenResponse tokenResponse = authService.authenticateUser(loginRequest);
        return ResponseEntity.ok(ApiResponse.success(tokenResponse, "Login successful."));
    }

    /**
     * Refreshes an expired access token.
     * Returns HTTP 200 OK on success.
     */
    @PostMapping("/refresh")
    @Operation(summary = "Refresh expired access token", description = "Acquires a fresh short-lived JWT Access Token using an active session Refresh Token.")
    public ResponseEntity<ApiResponse<TokenResponse>> refresh(@Valid @RequestBody RefreshTokenRequest refreshRequest) {
        TokenResponse tokenResponse = authService.refreshAccessToken(refreshRequest);
        return ResponseEntity.ok(ApiResponse.success(tokenResponse, "Access token refreshed successfully."));
    }
}
