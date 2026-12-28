package expert.nbt.nutrimind.support;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** URL checks for copied links that keep raw URLs and referral IDs out of diagnostics. */
public final class LinkContract {
    private LinkContract() { }

    public static URI requireHttpUrl(String value) {
        try {
            URI uri = URI.create(value);
            if (uri.isAbsolute() && uri.getHost() != null && uri.getUserInfo() == null
                    && ("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))) {
                return uri;
            }
        } catch (RuntimeException ignored) {
            // Keep the copied value out of the failure message.
        }
        throw new IllegalArgumentException("Expected an absolute HTTP(S) link");
    }

    public static void requireSameOriginAndPath(URI expected, URI actual) {
        if (!sameOrigin(expected, actual) || !equivalentPath(expected.getPath(), actual.getPath())) {
            throw new AssertionError("The opened page did not preserve the copied link origin and path"
                    + " (expected path=" + expected.getPath() + ", actual path=" + actual.getPath() + ")");
        }
    }

    private static boolean equivalentPath(String expected, String actual) {
        return normalizePath(expected).equals(normalizePath(actual));
    }

    private static String normalizePath(String path) {
        if (path == null || path.isBlank() || path.equals("/")) return "/";
        String normalized = path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
        return normalized.endsWith("/main.html")
                ? normalized.substring(0, normalized.length() - "/main.html".length()) : normalized;
    }

    public static String requireReferralId(URI uri) {
        String id = queryValue(uri, "refid");
        if (id == null || id.isBlank()) id = queryValue(uri, "ref_id");
        if (id == null || id.isBlank()) throw new IllegalArgumentException("The copied link has no non-empty refid");
        return id;
    }

    public static boolean hasReferralId(URI uri, String expectedId) {
        String actual = queryValue(uri, "refid");
        if (actual == null || actual.isBlank()) actual = queryValue(uri, "ref_id");
        return actual != null && actual.equals(expectedId);
    }

    private static String queryValue(URI uri, String key) {
        if (uri.getRawQuery() == null) return null;
        String found = null;
        for (String pair : uri.getRawQuery().split("&")) {
            String[] parts = pair.split("=", 2);
            String name = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
            if (key.equals(name.toLowerCase(Locale.ROOT))) {
                if (found != null) throw new IllegalArgumentException("The link contains multiple referral identifiers");
                found = parts.length == 1 ? "" : URLDecoder.decode(parts[1], StandardCharsets.UTF_8);
            }
        }
        return found;
    }

    private static boolean sameOrigin(URI expected, URI actual) {
        if (expected.getScheme() == null || actual.getScheme() == null
                || expected.getHost() == null || actual.getHost() == null
                || !expected.getScheme().equalsIgnoreCase(actual.getScheme())
                || !expected.getHost().equalsIgnoreCase(actual.getHost())) return false;
        return effectivePort(expected) == effectivePort(actual);
    }

    private static int effectivePort(URI uri) {
        if (uri.getPort() >= 0) return uri.getPort();
        return "https".equalsIgnoreCase(uri.getScheme()) ? 443 : 80;
    }
}
