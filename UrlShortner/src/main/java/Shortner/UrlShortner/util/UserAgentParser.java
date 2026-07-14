package Shortner.UrlShortner.util;

/**
 * Self-contained, lightweight parser to extract browser, operating system,
 * and device information from the client's HTTP User-Agent string.
 */
public class UserAgentParser {

    private UserAgentParser() {
        // Prevent instantiation of utility class
    }

    /**
     * Resolves Browser type from User-Agent string.
     */
    public static String getBrowser(String userAgent) {
        if (userAgent == null) return "Unknown";
        String ua = userAgent.toLowerCase();
        
        if (ua.contains("edge") || ua.contains("edg")) return "Edge";
        if (ua.contains("chrome") && !ua.contains("chromium")) return "Chrome";
        if (ua.contains("safari") && ua.contains("chrome")) return "Chrome";
        if (ua.contains("safari") && !ua.contains("chrome")) return "Safari";
        if (ua.contains("firefox")) return "Firefox";
        if (ua.contains("opera") || ua.contains("opr")) return "Opera";
        
        return "Other";
    }

    /**
     * Resolves Operating System from User-Agent string.
     */
    public static String getOperatingSystem(String userAgent) {
        if (userAgent == null) return "Unknown";
        String ua = userAgent.toLowerCase();
        
        if (ua.contains("windows")) return "Windows";
        if (ua.contains("macintosh") || ua.contains("mac os")) return "MacOS";
        if (ua.contains("iphone") || ua.contains("ipad")) return "iOS";
        if (ua.contains("android")) return "Android";
        if (ua.contains("linux")) return "Linux";
        
        return "Other";
    }

    /**
     * Resolves Device Category (Mobile, Tablet, Desktop) from User-Agent string.
     */
    public static String getDeviceType(String userAgent) {
        if (userAgent == null) return "Unknown";
        String ua = userAgent.toLowerCase();
        
        if (ua.contains("iphone") || (ua.contains("android") && ua.contains("mobile"))) return "Mobile";
        if (ua.contains("ipad") || (ua.contains("android") && !ua.contains("mobile"))) return "Tablet";
        
        return "Desktop";
    }
}
