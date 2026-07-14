package Shortner.UrlShortner.service;

import Shortner.UrlShortner.dto.*;
import Shortner.UrlShortner.entity.Role;
import Shortner.UrlShortner.entity.RoleName;
import Shortner.UrlShortner.entity.User;
import Shortner.UrlShortner.entity.RefreshToken;
import Shortner.UrlShortner.exception.ConflictException;
import Shortner.UrlShortner.exception.UnauthorizedException;
import Shortner.UrlShortner.repository.RoleRepository;
import Shortner.UrlShortner.repository.UserRepository;
import Shortner.UrlShortner.security.CustomUserDetails;
import Shortner.UrlShortner.security.JwtProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service managing user authentication operations: signup, login, and access token refresh.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final RefreshTokenService refreshTokenService;
    private final AuthenticationManager authenticationManager;

    /**
     * Constructor injection only.
     */
    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            JwtProvider jwtProvider,
            RefreshTokenService refreshTokenService,
            AuthenticationManager authenticationManager
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtProvider = jwtProvider;
        this.refreshTokenService = refreshTokenService;
        this.authenticationManager = authenticationManager;
    }

    /**
     * Registers a new user.
     * Encrypts the raw password and assigns the default ROLE_USER.
     */
    @Transactional
    public TokenResponse registerUser(SignupRequest signupRequest) {
        if (userRepository.existsByEmail(signupRequest.email())) {
            throw new ConflictException("Email address is already in use.");
        }

        // Fetch or auto-initialize default ROLE_USER to ensure out-of-the-box startup.
        Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseGet(() -> roleRepository.save(
                        Role.builder().name(RoleName.ROLE_USER).build()
                ));

        // Auto-initialize ROLE_ADMIN to facilitate test migrations.
        if (roleRepository.findByName(RoleName.ROLE_ADMIN).isEmpty()) {
            roleRepository.save(Role.builder().name(RoleName.ROLE_ADMIN).build());
        }

        User user = User.builder()
                .email(signupRequest.email())
                .password(passwordEncoder.encode(signupRequest.password()))
                .roles(new HashSet<>(Collections.singletonList(userRole)))
                .isBlocked(false)
                .build();

        User savedUser = userRepository.save(user);
        CustomUserDetails userDetails = new CustomUserDetails(savedUser);

        String accessToken = jwtProvider.generateToken(userDetails);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(savedUser.getId());

        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        return new TokenResponse(accessToken, refreshToken.getToken(), savedUser.getEmail(), roles);
    }

    /**
     * Authenticates a user credentials.
     * Generates a new access JWT and rotates session refresh tokens.
     */
    @Transactional
    public TokenResponse authenticateUser(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.email(), loginRequest.password())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        User user = userDetails.getUser();

        // Enforce account blocking check.
        if (user.isBlocked()) {
            throw new UnauthorizedException("Your account is blocked. Please contact system support.");
        }

        String accessToken = jwtProvider.generateToken(userDetails);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        return new TokenResponse(accessToken, refreshToken.getToken(), user.getEmail(), roles);
    }

    /**
     * Generates a new Access Token using a valid Refresh Token.
     */
    @Transactional
    public TokenResponse refreshAccessToken(RefreshTokenRequest refreshRequest) {
        String requestToken = refreshRequest.refreshToken();

        return refreshTokenService.findByToken(requestToken)
                .map(refreshTokenService::verifyExpiration)
                .map(RefreshToken::getUser)
                .map(user -> {
                    CustomUserDetails userDetails = new CustomUserDetails(user);
                    if (user.isBlocked()) {
                        throw new UnauthorizedException("Your account is blocked. Please contact system support.");
                    }
                    String newAccessToken = jwtProvider.generateToken(userDetails);
                    List<String> roles = userDetails.getAuthorities().stream()
                            .map(GrantedAuthority::getAuthority)
                            .collect(Collectors.toList());
                    return new TokenResponse(newAccessToken, requestToken, user.getEmail(), roles);
                })
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token. Please sign in again."));
    }
}
