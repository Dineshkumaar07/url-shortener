package com.urlshortener.link;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;
import java.util.regex.Pattern;
@Component
public class UrlValidator {
    private static final int MAX_LENGTH = 2048;
    private static final Pattern IPV4 = Pattern.compile("\\d{1,3}(\\.\\d{1,3}){3}");
    // the last label is a number, which no real domain has
    private static final Pattern NUMERIC_HOST = Pattern.compile("(?i)(.*\\.)?(\\d+|0x[0-9a-f]*)");
    private final String ownHost;

    public UrlValidator(@Value("${app.base-url}") String baseUrl) {
        this.ownHost = URI.create(baseUrl).getHost();
    }

    public boolean isValid(String url) {
        if (url == null || url.isBlank() || url.length() > MAX_LENGTH) {
            return false;
        }

        URI uri;
        try {
            uri = new URI(url);
        } catch (URISyntaxException e) {
            return false;
        }

        String scheme = uri.getScheme();
        if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) {
            return false;
        }

        String host = uri.getHost();
        if (host == null) {
            return false;
        }
        // "localhost." with a trailing dot is the same host as "localhost"
        if (host.endsWith(".")) {
            host = host.substring(0, host.length() - 1);
        }
        if (host.equalsIgnoreCase("localhost") || host.equalsIgnoreCase(ownHost)) {
            return false;
        }

        if (isIpAddress(host)) {
            return !isBlockedIp(host);
        }
        // Browsers read hosts such as 2130706433 or 0x7f000001 as IP addresses
        return !NUMERIC_HOST.matcher(host).matches();
    }

    private boolean isIpAddress(String host) {
        // IPv4 looks like 1.2.3.4; only IPv6 contains a colon
        return IPV4.matcher(host).matches() || host.contains(":");
    }

    // Call only with an IP address: getByName does a DNS lookup for names
    private boolean isBlockedIp(String host) {
        try {
            InetAddress address = InetAddress.getByName(host);
            return address.isLoopbackAddress()
                    || address.isSiteLocalAddress()
                    || address.isLinkLocalAddress()
                    || address.isAnyLocalAddress()
                    || isUniqueLocalIpv6(address);
        } catch (UnknownHostException e) {
            return true; // looks like an IP but is not one, e.g. 999.999.999.999
        }
    }

    // IPv6 private range fc00::/7, which isSiteLocalAddress() does not cover
    private boolean isUniqueLocalIpv6(InetAddress address) {
        return address instanceof Inet6Address && (address.getAddress()[0] & 0xfe) == 0xfc;
    }
}
