package Shortner.UrlShortner.controller;

import Shortner.UrlShortner.entity.Url;
import Shortner.UrlShortner.exception.BadRequestException;
import Shortner.UrlShortner.exception.ResourceNotFoundException;
import Shortner.UrlShortner.repository.UrlRepository;
import Shortner.UrlShortner.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.Instant;

/**
 * Controller handling public redirect lookups.
 * Resolves short codes, performs expiration audits, captures client metadata,
 * triggers async analytics tracking, and redirects browsers.
 */
@RestController
@RequestMapping("/r")
@Tag(name = "Redirect Engine", description = "Endpoint handling rapid HTTP short code redirects to target long URLs, capturing client request analytics asynchronously.")
public class RedirectController {

    private final UrlRepository urlRepository;
    private final AnalyticsService analyticsService;

    public RedirectController(UrlRepository urlRepository, AnalyticsService analyticsService) {
        this.urlRepository = urlRepository;
        this.analyticsService = analyticsService;
    }

    /**
     * Resolves a short code and redirects to target destination.
     * Captures browser context details and redirects using HTTP 302 FOUND.
     */
    @GetMapping("/{shortCode}")
    @Operation(summary = "Redirect to target URL", description = "Performs a temporary HTTP 302 redirect to the original destination URL, firing off background analytics processing.")
    public ResponseEntity<Void> redirect(
            @PathVariable String shortCode,
            HttpServletRequest request
    ) {
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException("Short URL mapping not found for code: " + shortCode));

        // Audit expiration limits
        if (url.getExpirationDate() != null && url.getExpirationDate().isBefore(Instant.now())) {
            throw new BadRequestException("This short URL has expired.");
        }

        // Read client context headers
        String userAgent = request.getHeader(HttpHeaders.USER_AGENT);
        String referrer = request.getHeader(HttpHeaders.REFERER);
        String clientIp = getClientIp(request);

        // Async analytics logging: offloaded from user thread context path
        analyticsService.captureRedirectAnalytics(url.getId(), userAgent, clientIp, referrer);

        // Direct client browser using HTTP 302 FOUND location headers
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(url.getLongUrl()))
                .build();
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            // First IP in the list represents client; subsequent IPs represent routing proxy nodes.
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
