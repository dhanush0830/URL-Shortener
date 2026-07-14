package Shortner.UrlShortner.security;

import Shortner.UrlShortner.dto.ApiErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Custom Authentication Entry Point.
 * Triggered when an unauthenticated client requests a protected resource.
 * Writes a standardized JSON error response directly to the HttpServletResponse output stream.
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    /**
     * Constructor injection ensures we have the system configured Jackson object mapper
     * for JSON serialization.
     */
    public JwtAuthenticationEntryPoint(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException {
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        ApiErrorResponse apiError = ApiErrorResponse.of("Authentication is required to access this resource.");
        
        // Write JSON payload using Jackson mapper
        response.getWriter().write(objectMapper.writeValueAsString(apiError));
    }
}
