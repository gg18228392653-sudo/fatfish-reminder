package com.dayu.xueyetixing;

import java.net.URI;
import java.util.Locale;

public final class SchoolWebPolicy {
    private volatile String selectedHost = "";
    private volatile int selectedHttpPort = -1;
    private volatile boolean httpConfirmed;
    private final java.util.Set<String> httpsUpgrades = new java.util.HashSet<>();

    public static boolean validUrl(String value) {
        return parse(value) != null;
    }

    public static boolean isHttp(String value) {
        URI uri = parse(value);
        return uri != null && "http".equalsIgnoreCase(uri.getScheme());
    }

    public static String host(String value) {
        URI uri = parse(value);
        return uri == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
    }

    public static String site(String value) {
        URI uri = parse(value);
        if (uri == null) return "";
        int port = uri.getPort();
        return uri.getHost().toLowerCase(Locale.ROOT) + (port < 0 ? "" : ":" + port);
    }

    public static String httpsVersion(String value) {
        URI uri = parse(value);
        if (uri == null || !"http".equalsIgnoreCase(uri.getScheme())) return "";
        int port = uri.getPort();
        return "https://" + uri.getHost().toLowerCase(Locale.ROOT) + (port < 0 || port == 80 ? "" : ":" + port)
                + (uri.getRawPath() == null ? "" : uri.getRawPath())
                + (uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery())
                + (uri.getRawFragment() == null ? "" : "#" + uri.getRawFragment());
    }

    public boolean select(String value) {
        URI uri = parse(value);
        clear();
        if (uri == null) return false;
        selectedHost = uri.getHost().toLowerCase(Locale.ROOT);
        int port = uri.getPort();
        selectedHttpPort = port < 0 || ("https".equalsIgnoreCase(uri.getScheme()) && port == 443)
                ? 80 : port;
        return true;
    }

    public boolean canConfirmHttp(String value) {
        URI uri = parse(value);
        return uri != null && "http".equalsIgnoreCase(uri.getScheme())
                && !selectedHost.isEmpty()
                && selectedHost.equals(uri.getHost().toLowerCase(Locale.ROOT))
                && (uri.getPort() < 0 ? 80 : uri.getPort()) == selectedHttpPort;
    }

    public String httpsUpgradeOnce(String value) {
        if (!canConfirmHttp(value)) return "";
        String secure = httpsVersion(value);
        return !secure.isEmpty() && httpsUpgrades.add(secure) ? secure : "";
    }

    public boolean confirmHttp(String value) {
        if (!canConfirmHttp(value)) return false;
        httpConfirmed = true;
        return true;
    }

    public boolean allows(String value) {
        URI uri = parse(value);
        if (uri == null) return false;
        return "https".equalsIgnoreCase(uri.getScheme()) || (httpConfirmed && canConfirmHttp(value));
    }

    public void clear() {
        httpConfirmed = false;
        selectedHost = "";
        selectedHttpPort = -1;
        httpsUpgrades.clear();
    }

    private static URI parse(String value) {
        if (value == null || value.isEmpty() || !value.equals(value.trim())) return null;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c <= 32 || c == 127 || c == '\\') return null;
        }
        try {
            URI uri = new URI(value);
            String scheme = uri.getScheme();
            if (!("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme))
                    || uri.isOpaque() || uri.getRawUserInfo() != null || uri.getHost() == null
                    || uri.getHost().isEmpty() || uri.getPort() == 0 || uri.getPort() > 65535
                    || uri.getRawAuthority().endsWith(":")) return null;
            return uri;
        } catch (Exception ignored) {
            return null;
        }
    }
}
