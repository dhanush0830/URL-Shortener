package Shortner.UrlShortner.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test for Base62Encoder utility class.
 */
class Base62EncoderTest {

    @Test
    void testEncodeDecodeZero() {
        String encoded = Base62Encoder.encode(0);
        assertEquals("0", encoded);
        assertEquals(0, Base62Encoder.decode(encoded));
    }

    @Test
    void testEncodeDecodeLargeNumber() {
        long original = 99999999999L;
        String encoded = Base62Encoder.encode(original);
        assertEquals(original, Base62Encoder.decode(encoded));
    }

    @Test
    void testEncodeDecodeConsistency() {
        for (long i = 1; i < 5000; i++) {
            String encoded = Base62Encoder.encode(i);
            long decoded = Base62Encoder.decode(encoded);
            assertEquals(i, decoded, "Encoding/Decoding roundtrip failed at: " + i);
        }
    }
}
