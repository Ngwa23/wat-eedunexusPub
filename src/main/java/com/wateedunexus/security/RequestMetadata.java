package com.wateedunexus.security;

import jakarta.servlet.http.HttpServletRequest;

/** Extracts a client IP address and a human-readable device string from a request. */
public final class RequestMetadata {

    private RequestMetadata() {}

    /** Prefers X-Forwarded-For (set by a reverse proxy/load balancer) over the raw socket address. */
    public static String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        return request.getRemoteAddr();
    }

    /** True for loopback/private-range/Docker-internal addresses — nothing a public geo-IP lookup can resolve. */
    public static boolean isPrivateOrLocal(String ip) {
        if (ip == null || ip.isBlank()) return true;
        if (ip.equals("127.0.0.1") || ip.equals("0:0:0:0:0:0:0:1") || ip.equals("::1")) return true;
        if (ip.startsWith("10.") || ip.startsWith("192.168.")) return true;
        if (ip.startsWith("172.")) {
            String[] parts = ip.split("\\.");
            if (parts.length > 1) {
                try {
                    int second = Integer.parseInt(parts[1]);
                    if (second >= 16 && second <= 31) return true;
                } catch (NumberFormatException ignored) { /* fall through */ }
            }
        }
        return false;
    }

    /** A short "Browser on OS" string parsed from a User-Agent header, e.g. "Chrome on Windows". */
    public static String parseDevice(String userAgent) {
        if (userAgent == null || userAgent.isBlank()) return "Unknown Device";

        String browser;
        if (userAgent.contains("Edg/")) browser = "Edge";
        else if (userAgent.contains("OPR/") || userAgent.contains("Opera")) browser = "Opera";
        else if (userAgent.contains("CriOS/")) browser = "Chrome";
        else if (userAgent.contains("FxiOS/") || userAgent.contains("Firefox/")) browser = "Firefox";
        else if (userAgent.contains("Chrome/")) browser = "Chrome";
        else if (userAgent.contains("Safari/") && userAgent.contains("Version/")) browser = "Safari";
        else browser = "Unknown Browser";

        String os;
        if (userAgent.contains("Windows")) os = "Windows";
        else if (userAgent.contains("iPhone")) os = "iPhone";
        else if (userAgent.contains("iPad")) os = "iPad";
        else if (userAgent.contains("Mac OS X")) os = "macOS";
        else if (userAgent.contains("Android")) os = "Android";
        else if (userAgent.contains("Linux")) os = "Linux";
        else os = "Unknown OS";

        return browser + " on " + os;
    }
}
