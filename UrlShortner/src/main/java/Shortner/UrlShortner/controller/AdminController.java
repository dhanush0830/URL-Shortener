package Shortner.UrlShortner.controller;

import Shortner.UrlShortner.dto.ApiResponse;
import Shortner.UrlShortner.dto.PageResponse;
import Shortner.UrlShortner.dto.PlatformAnalyticsResponse;
import Shortner.UrlShortner.dto.UserResponse;
import Shortner.UrlShortner.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller exposing administrative console endpoints.
 * Secured at the class level to require ROLE_ADMIN role.
 */
@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin Console", description = "Administrative control panel endpoints. Restricted to administrators (ROLE_ADMIN).")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    /**
     * Lists all registered platform users.
     */
    @GetMapping("/users")
    @Operation(summary = "List all registered users", description = "Retrieves a paginated list of all users registered on the platform.")
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction
    ) {
        Sort sort = direction.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        PageResponse<UserResponse> response = adminService.listAllUsers(pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Suspends a user account.
     */
    @PutMapping("/users/{userId}/block")
    @Operation(summary = "Block a user account", description = "Suspends a user account, terminating their ability to log in or refresh tokens.")
    public ResponseEntity<ApiResponse<Void>> blockUser(@PathVariable Long userId) {
        adminService.blockUser(userId);
        return ResponseEntity.ok(ApiResponse.success("User account blocked successfully."));
    }

    /**
     * Re-activates a user account.
     */
    @PutMapping("/users/{userId}/unblock")
    @Operation(summary = "Unblock a user account", description = "Re-activates a suspended user account.")
    public ResponseEntity<ApiResponse<Void>> unblockUser(@PathVariable Long userId) {
        adminService.unblockUser(userId);
        return ResponseEntity.ok(ApiResponse.success("User account unblocked successfully."));
    }

    /**
     * Deletes any URL by ID (admin override).
     */
    @DeleteMapping("/urls/{urlId}")
    @Operation(summary = "Delete any short URL mapping", description = "Administrative override permitting permanent deletion of any short code on the platform.")
    public ResponseEntity<ApiResponse<Void>> deleteUrl(@PathVariable Long urlId) {
        adminService.deleteAnyUrl(urlId);
        return ResponseEntity.ok(ApiResponse.success("URL deleted successfully."));
    }

    /**
     * Retrieves global stats metrics.
     */
    @GetMapping("/analytics")
    @Operation(summary = "Get global platform analytics", description = "Gathers total metrics and client browser/OS/device distributions for system monitoring.")
    public ResponseEntity<ApiResponse<PlatformAnalyticsResponse>> getPlatformAnalytics() {
        PlatformAnalyticsResponse response = adminService.getPlatformAnalytics();
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
