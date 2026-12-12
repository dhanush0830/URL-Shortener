package Shortner.UrlShortner.service;

import Shortner.UrlShortner.dto.PageResponse;
import Shortner.UrlShortner.dto.UrlRequest;
import Shortner.UrlShortner.dto.UrlResponse;
import Shortner.UrlShortner.entity.Url;
import Shortner.UrlShortner.entity.User;
import Shortner.UrlShortner.exception.ConflictException;
import Shortner.UrlShortner.exception.ResourceNotFoundException;
import Shortner.UrlShortner.exception.UnauthorizedException;
import Shortner.UrlShortner.repository.AnalyticsRepository;
import Shortner.UrlShortner.repository.UrlRepository;
import Shortner.UrlShortner.repository.UserRepository;
import Shortner.UrlShortner.util.ShortCodeGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Service orchestrating URL business operations: creation, updates, deletions, and lookup.
 */
@Service
public class UrlService {

    private final UrlRepository urlRepository;
    private final UserRepository userRepository;
    private final AnalyticsRepository analyticsRepository;
    private final ShortCodeGenerator shortCodeGenerator;

    @Value("${app.base-url}")
    private String baseUrl;

    /**
     * Constructor Injection only.
     */
    public UrlService(
            UrlRepository urlRepository,
            UserRepository userRepository,
            AnalyticsRepository analyticsRepository,
            ShortCodeGenerator shortCodeGenerator
    ) {
        this.urlRepository = urlRepository;
        this.userRepository = userRepository;
        this.analyticsRepository = analyticsRepository;
        this.shortCodeGenerator = shortCodeGenerator;
    }

    /**
     * Generates a short code and maps it to a long URL.
     * Supports optional guest URLs (currentUserEmail = null) and custom aliases.
     */
    @Transactional
    public UrlResponse createShortUrl(UrlRequest request, String currentUserEmail) {
        User user = null;
        if (StringUtils.hasText(currentUserEmail)) {
            user = userRepository.findByEmail(currentUserEmail)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + currentUserEmail));
        }

        String shortCode;
        if (StringUtils.hasText(request.customAlias())) {
            shortCode = request.customAlias();
            if (urlRepository.existsByShortCode(shortCode)) {
                throw new ConflictException("Custom alias '" + shortCode + "' is already in use.");
            }
        } else {
            // Collision-retry loop for random 6-character codes
            int retries = 0;
            do {
                shortCode = shortCodeGenerator.generateRandomCode();
                retries++;
            } while (urlRepository.existsByShortCode(shortCode) && retries < 5);

            if (urlRepository.existsByShortCode(shortCode)) {
                // High load fallback: Use Snowflake-based ID encoding (guaranteed unique) to bypass DB collision blocks.
                shortCode = shortCodeGenerator.generateIdBasedCode();
            }
        }

        Url url = Url.builder()
                .longUrl(request.longUrl())
                .shortCode(shortCode)
                .expirationDate(request.expirationDate())
                .user(user)
                .build();

        Url savedUrl = urlRepository.save(url);
        return mapToResponse(savedUrl);
    }

    @Transactional(readOnly = true)
    public UrlResponse getUrlById(Long id, String currentUserEmail) {
        Url url = fetchAndValidateOwnership(id, currentUserEmail);
        return mapToResponse(url);
    }

    @Transactional
    public UrlResponse updateUrl(Long id, UrlRequest request, String currentUserEmail) {
        Url url = fetchAndValidateOwnership(id, currentUserEmail);

        url.setLongUrl(request.longUrl());
        url.setExpirationDate(request.expirationDate());

        Url updatedUrl = urlRepository.save(url);
        return mapToResponse(updatedUrl);
    }

    @Transactional
    public void deleteUrl(Long id, String currentUserEmail) {
        Url url = fetchAndValidateOwnership(id, currentUserEmail);
        analyticsRepository.deleteByUrlId(url.getId());
        urlRepository.delete(url);
    }

    @Transactional(readOnly = true)
    public PageResponse<UrlResponse> listUserUrls(String currentUserEmail, Pageable pageable) {
        User user = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + currentUserEmail));

        Page<Url> urlPage = urlRepository.findByUser(user, pageable);
        return PageResponse.from(urlPage.map(this::mapToResponse));
    }

    @Transactional(readOnly = true)
    public PageResponse<UrlResponse> searchUserUrls(String keyword, String currentUserEmail, Pageable pageable) {
        User user = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + currentUserEmail));

        Page<Url> urlPage = urlRepository.searchUrls(user, keyword, pageable);
        return PageResponse.from(urlPage.map(this::mapToResponse));
    }

    /**
     * Utility method verifying URL existence and validating owner authorization.
     */
    private Url fetchAndValidateOwnership(Long id, String currentUserEmail) {
        Url url = urlRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("URL not found with id: " + id));

        if (url.getUser() == null || !url.getUser().getEmail().equals(currentUserEmail)) {
            throw new UnauthorizedException("You do not have permission to view or manage this URL.");
        }
        return url;
    }

    private UrlResponse mapToResponse(Url url) {
        String shortUrl = baseUrl + url.getShortCode();
        return new UrlResponse(
                url.getId(),
                url.getLongUrl(),
                shortUrl,
                url.getShortCode(),
                url.getClicks(),
                url.getCreatedAt(),
                url.getExpirationDate(),
                url.getLastAccessed()
        );
    }
}
