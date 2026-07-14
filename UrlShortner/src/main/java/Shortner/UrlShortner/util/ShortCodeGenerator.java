package Shortner.UrlShortner.util;

import org.springframework.stereotype.Component;
import java.security.SecureRandom;

/**
 * Utility Component for generating short code identifiers.
 * Supports both Snowflake ID Base62-encoded strings (collision-free)
 * and Cryptographically Secure Random strings (collision check required).
 */
@Component
public class ShortCodeGenerator {

    private static final String ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int CODE_LENGTH = 6;
    private final SecureRandom random = new SecureRandom();
    private final SnowflakeIdGenerator snowflakeIdGenerator;

    /**
     * Constructor injection only.
     */
    public ShortCodeGenerator(SnowflakeIdGenerator snowflakeIdGenerator) {
        this.snowflakeIdGenerator = snowflakeIdGenerator;
    }

    /**
     * Generates a unique Base62 short code based on a distributed Snowflake ID.
     * Guaranteed to be unique and collision-free without database checks.
     */
    public String generateIdBasedCode() {
        long uniqueId = snowflakeIdGenerator.nextId();
        return Base62Encoder.encode(uniqueId);
    }

    /**
     * Generates a cryptographically secure random Base62 string of fixed length (6).
     * Collisions are theoretically possible and must be handled using retry loops.
     */
    public String generateRandomCode() {
        StringBuilder sb = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }
}
