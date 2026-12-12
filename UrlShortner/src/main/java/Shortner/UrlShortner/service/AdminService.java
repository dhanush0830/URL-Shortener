package Shortner.UrlShortner.service;

import Shortner.UrlShortner.dto.PageResponse;
import Shortner.UrlShortner.dto.PlatformAnalyticsResponse;
import Shortner.UrlShortner.dto.UserResponse;
import Shortner.UrlShortner.entity.RoleName;
import Shortner.UrlShortner.entity.User;
import Shortner.UrlShortner.exception.BadRequestException;
import Shortner.UrlShortner.exception.ResourceNotFoundException;
import Shortner.UrlShortner.repository.AnalyticsRepository;
import Shortner.UrlShortner.repository.UrlRepository;
import Shortner.UrlShortner.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service managing administrative dashboard operations and platform analytics.
 */
@Service
public class AdminService {

    private final UserRepository userRepository;
    private final UrlRepository urlRepository;
    private final AnalyticsRepository analyticsRepository;

    public AdminService(
            UserRepository userRepository,
            UrlRepository urlRepository,
            AnalyticsRepository analyticsRepository
    ) {
        this.userRepository = userRepository;
        this.urlRepository = urlRepository;
        this.analyticsRepository = analyticsRepository;
    }

    /**
     * Lists all registered users.
     */
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> listAllUsers(Pageable pageable) {
        Page<User> userPage = userRepository.findAll(pageable);
        return PageResponse.from(userPage.map(this::mapToUserResponse));
    }

    /**
     * Blocks a user account.
     * Restricts blocking of administrator accounts to prevent locking out the admin user.
     */
    @Transactional
    public void blockUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // Safety Guard: Prevent blocking ADMIN accounts.
        boolean isAdmin = user.getRoles().stream()
                .anyMatch(role -> role.getName() == RoleName.ROLE_ADMIN);
        if (isAdmin) {
            throw new BadRequestException("Administrator accounts cannot be blocked.");
        }

        user.setBlocked(true);
        userRepository.save(user);
    }

    /**
     * Unblocks a user account.
     */
    @Transactional
    public void unblockUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        user.setBlocked(false);
        userRepository.save(user);
    }

    /**
     * Deletes any URL by ID (admin privilege).
     */
    @Transactional
    public void deleteAnyUrl(Long urlId) {
        if (!urlRepository.existsById(urlId)) {
            throw new ResourceNotFoundException("URL not found with id: " + urlId);
        }
        analyticsRepository.deleteByUrlId(urlId);
        urlRepository.deleteById(urlId);
    }

    /**
     * Gathers platform-wide usage metrics and browser/OS/device distributions.
     */
    @Transactional(readOnly = true)
    public PlatformAnalyticsResponse getPlatformAnalytics() {
        long totalUsers = userRepository.count();
        long totalUrls = urlRepository.count();
        long totalClicks = urlRepository.getTotalClicks();

        Map<String, Long> browserDist = convertToMap(analyticsRepository.getBrowserDistribution());
        Map<String, Long> osDist = convertToMap(analyticsRepository.getOsDistribution());
        Map<String, Long> deviceDist = convertToMap(analyticsRepository.getDeviceDistribution());

        return new PlatformAnalyticsResponse(
                totalUrls,
                totalClicks,
                totalUsers,
                browserDist,
                osDist,
                deviceDist
        );
    }

    private Map<String, Long> convertToMap(List<Object[]> results) {
        return results.stream()
                .collect(Collectors.toMap(
                        row -> row[0] != null ? row[0].toString() : "Unknown",
                        row -> (Long) row[1]
                ));
    }

    private UserResponse mapToUserResponse(User user) {
        List<String> roles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toList());

        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.isBlocked(),
                roles,
                user.getCreatedAt()
        );
    }
}
