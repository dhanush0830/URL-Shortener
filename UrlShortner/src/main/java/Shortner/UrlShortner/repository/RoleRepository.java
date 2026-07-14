package Shortner.UrlShortner.repository;

import Shortner.UrlShortner.entity.Role;
import Shortner.UrlShortner.entity.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * Spring Data JPA Repository for Role entities.
 * Handles database operations for user role metadata.
 */
public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
}
