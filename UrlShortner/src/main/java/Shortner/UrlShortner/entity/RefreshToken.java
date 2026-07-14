package Shortner.UrlShortner.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

/**
 * Entity representing Refresh Tokens for authentication lifecycle.
 * Maps to the 'refresh_tokens' table.
 */
@Entity
@Table(name = "refresh_tokens", indexes = {
    @Index(name = "idx_refresh_tokens_token", columnList = "token")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String token;

    @Column(nullable = false)
    private Instant expiryDate;

    /**
     * Lazy loading is configured to prevent fetching user details until the token is verified.
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private User user;
}
