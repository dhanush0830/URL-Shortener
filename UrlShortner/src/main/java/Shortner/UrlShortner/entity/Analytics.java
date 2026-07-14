package Shortner.UrlShortner.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

/**
 * Entity representing tracking analytics for redirects.
 * Maps to the 'analytics' table.
 */
@Entity
@Table(name = "analytics", indexes = {
    @Index(name = "idx_analytics_url_id", columnList = "url_id"),
    @Index(name = "idx_analytics_click_time", columnList = "clickTime")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Analytics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String browser;
    
    private String os;
    
    private String device;
    
    private String ipAddress;
    
    private String referrer;

    @Column(nullable = false)
    private Instant clickTime;

    /**
     * Lazy loading is critical. Optional = false maps to a NOT NULL constraint on url_id.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "url_id", nullable = false)
    private Url url;

    @PrePersist
    protected void onCreate() {
        clickTime = Instant.now();
    }
}
