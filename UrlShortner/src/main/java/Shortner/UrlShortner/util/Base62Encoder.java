package Shortner.UrlShortner.util;

/**
 * Utility class for converting base-10 numbers to base-62 strings and vice versa.
 * Used to compress numeric IDs into compact short codes.
 */
public class Base62Encoder {

    private static final String ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int BASE = ALPHABET.length();

    private Base62Encoder() {
        // Private constructor to prevent instantiation of utility class
    }

    /**
     * Encodes a standard base-10 long integer into a Base62 string.
     */
    public static String encode(long number) {
        if (number == 0) {
            return String.valueOf(ALPHABET.charAt(0));
        }
        
        StringBuilder sb = new StringBuilder();
        long temp = number;
        while (temp > 0) {
            sb.append(ALPHABET.charAt((int) (temp % BASE)));
            temp /= BASE;
        }
        
        return sb.reverse().toString();
    }

    /**
     * Decodes a Base62 string back into a base-10 long integer.
     */
    public static long decode(String str) {
        long number = 0;
        for (int i = 0; i < str.length(); i++) {
            number = number * BASE + ALPHABET.indexOf(str.charAt(i));
        }
        return number;
    }
}
