package Shortner.UrlShortner.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

/**
 * Entity representing a shortened URL mapping.
 * Maps to the 'urls' table in the database.
 */
@Entity
@Table(name = "urls", indexes = {
    @Index(name = "idx_urls_short_code", columnList = "shortCode")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Url {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Set length to 2048 since maximum URL length supported by standard browsers is 2048 characters.
     */
    @Column(nullable = false, length = 2048)
    private String longUrl;

    /**
     * Stored unique code (e.g., generated Base62 hash or user custom alias).
     * Set to length 50 to accommodate custom aliases.
     */
    @Column(unique = true, nullable = false, length = 50)
    private String shortCode;

    @Builder.Default
    @Column(nullable = false)
    private long clicks = 0L;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Expiration date of the URL. Null means it never expires.
     */
    private Instant expirationDate;

    /**
     * Tracks when the URL was last accessed/redirected.
     */
    private Instant lastAccessed;

    /**
     * Lazy loading is critical here to prevent fetching owner user metadata
     * during high-speed redirect queries.
     * Nullable to allow guest (anonymous) URL generation.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
